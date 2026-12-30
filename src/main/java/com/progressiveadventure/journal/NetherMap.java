package com.progressiveadventure.journal;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.material.Fluids;

import java.util.List;

/**
 * The Nether page of the journal. A top-down view only shows the bedrock roof, so the Nether map is flat: per block
 * the biome (the most common one over several heights, the same for everyone), lava seas and lakes (seen looking down
 * through the first open cave under the roof), and the real shapes of structures (from their pieces, drawn as soon
 * as the chunk is drawn: the journal is meant to help find fortresses). Each pixel is one byte in its own format, not
 * a vanilla map colour; the client paints it with its own colours (lava partly see-through).
 */
public final class NetherMap {
	// Pixel bits: 0-2 biome (never 0, so a drawn pixel is never 0), 4-6 structure, 7 lava
	public static final int BIOME_WASTES = 1;
	public static final int BIOME_CRIMSON = 2;
	public static final int BIOME_WARPED = 3;
	public static final int BIOME_SOUL_SAND = 4;
	public static final int BIOME_BASALT = 5;
	/** A biome from another mod. */
	public static final int BIOME_OTHER = 6;
	public static final int STRUCTURE_NONE = 0;
	public static final int STRUCTURE_FORTRESS = 1;
	public static final int STRUCTURE_BASTION = 2;
	public static final int STRUCTURE_RUINED_PORTAL = 3;
	/** A structure from another mod. */
	public static final int STRUCTURE_OTHER = 4;
	private static final int LAVA_BIT = 0x80;

	/** Heights the biome is read at; Nether biomes change with height, the most common one wins. */
	private static final int[] BIOME_HEIGHTS = {32, 48, 64, 80, 96};

	private NetherMap() {
	}

	public static int biome(byte pixel) {
		return pixel & 0x07;
	}

	public static int structure(byte pixel) {
		return (pixel >> 4) & 0x07;
	}

	public static boolean lava(byte pixel) {
		return (pixel & LAVA_BIT) != 0;
	}

	private static byte pixel(int biome, int structure, boolean lava) {
		return (byte) (biome | structure << 4 | (lava ? LAVA_BIT : 0));
	}

	static byte[] drawChunk(ServerLevel level, LevelChunk chunk) {
		int minX = chunk.getPos().getMinBlockX();
		int minZ = chunk.getPos().getMinBlockZ();
		int[] structures = structures(level, chunk, minX, minZ);
		int roofY = level.getMinY() + level.dimensionType().logicalHeight() - 1;
		byte[] pixels = new byte[JournalMap.CHUNK_PIXELS];
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int x = 0; x < 16; x++) {
			for (int z = 0; z < 16; z++) {
				int worldX = minX + x;
				int worldZ = minZ + z;
				int index = z * 16 + x;
				pixels[index] = pixel(biome(level, worldX, worldZ, pos), structures[index], lavaBelowRoof(level, chunk, worldX, worldZ, roofY, pos));
			}
		}
		return pixels;
	}

	private static int biome(ServerLevel level, int x, int z, BlockPos.MutableBlockPos pos) {
		int[] counts = new int[BIOME_OTHER + 1];
		int best = BIOME_WASTES;
		for (int y : BIOME_HEIGHTS) {
			int biome = biomeIndex(level.getBiome(pos.set(x, y, z)));
			if (++counts[biome] > counts[best]) {
				best = biome;
			}
		}
		return best;
	}

	private static int biomeIndex(Holder<Biome> biome) {
		if (biome.is(Biomes.NETHER_WASTES)) {
			return BIOME_WASTES;
		} else if (biome.is(Biomes.CRIMSON_FOREST)) {
			return BIOME_CRIMSON;
		} else if (biome.is(Biomes.WARPED_FOREST)) {
			return BIOME_WARPED;
		} else if (biome.is(Biomes.SOUL_SAND_VALLEY)) {
			return BIOME_SOUL_SAND;
		} else if (biome.is(Biomes.BASALT_DELTAS)) {
			return BIOME_BASALT;
		}
		return BIOME_OTHER;
	}

	/**
	 * Looks down from the roof: through the solid roof, then through the first open space under it. Lava where that
	 * look lands is a lava sea or lake. Only lava source blocks count, so lava falls don't speckle the map.
	 */
	private static boolean lavaBelowRoof(ServerLevel level, LevelChunk chunk, int x, int z, int roofY, BlockPos.MutableBlockPos pos) {
		int minY = level.getMinY();
		int y = roofY;
		while (y > minY && !chunk.getBlockState(pos.set(x, y, z)).isAir()) {
			y--;
		}
		while (y > minY && chunk.getBlockState(pos.set(x, y, z)).isAir()) {
			y--;
		}
		return chunk.getFluidState(pos.set(x, y, z)).isSourceOfType(Fluids.LAVA);
	}

	/** Per pixel, the structure whose piece covers that column (any height), or none. */
	private static int[] structures(ServerLevel level, LevelChunk chunk, int minX, int minZ) {
		int[] result = new int[JournalMap.CHUNK_PIXELS];
		if (chunk.getAllReferences().isEmpty()) {
			return result;
		}
		List<StructureStart> starts = level.structureManager().startsForStructure(chunk.getPos().x(), chunk.getPos().z(), structure -> true);
		var registry = level.registryAccess().lookupOrThrow(Registries.STRUCTURE);
		for (StructureStart start : starts) {
			Identifier id = registry.getKey(start.getStructure());
			int kind = structureKind(id);
			for (StructurePiece piece : start.getPieces()) {
				BoundingBox box = piece.getBoundingBox();
				int fromX = Math.max(box.minX(), minX);
				int toX = Math.min(box.maxX(), minX + 15);
				int fromZ = Math.max(box.minZ(), minZ);
				int toZ = Math.min(box.maxZ(), minZ + 15);
				for (int x = fromX; x <= toX; x++) {
					for (int z = fromZ; z <= toZ; z++) {
						result[(z - minZ) * 16 + (x - minX)] = kind;
					}
				}
			}
		}
		return result;
	}

	private static int structureKind(Identifier id) {
		if (id == null) {
			return STRUCTURE_OTHER;
		} else if (is(id, BuiltinStructures.FORTRESS)) {
			return STRUCTURE_FORTRESS;
		} else if (is(id, BuiltinStructures.BASTION_REMNANT)) {
			return STRUCTURE_BASTION;
		} else if (id.getNamespace().equals("minecraft") && id.getPath().startsWith("ruined_portal")) {
			return STRUCTURE_RUINED_PORTAL;
		}
		return STRUCTURE_OTHER;
	}

	private static boolean is(Identifier id, ResourceKey<?> key) {
		return key.identifier().equals(id);
	}
}
