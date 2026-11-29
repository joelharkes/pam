package com.progressiveadventure.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.progressiveadventure.ProgressiveAdventure;
import com.progressiveadventure.client.screen.JournalScreen;
import com.progressiveadventure.journal.ExplorersJournalItem;
import com.progressiveadventure.journal.JournalContent;
import com.progressiveadventure.journal.Journals;
import com.progressiveadventure.journal.NetherMap;
import com.progressiveadventure.network.JournalMapPayload;
import com.progressiveadventure.network.JournalMapRequestPayload;
import com.progressiveadventure.network.JournalMarkersPayload;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.data.AtlasIds;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.material.MapColor;

import java.util.Arrays;
import java.util.List;

/**
 * Client side of the Explorer's Journal: the part of the shared maps (Overworld and Nether) this client has seen (per
 * connection), the markers of the world you're in, asking the server for updates, and the 128×128 texture shown when
 * you hold a journal in your hand. The journal always shows the map of the world you're in.
 */
public final class JournalClient {
	/** The held map shows this many blocks around you, like a vanilla map at its closest zoom. */
	public static final int HELD_BLOCKS = 128;
	private static final Identifier HELD_TEXTURE = ProgressiveAdventure.id("journal_held");
	private static final int REQUEST_INTERVAL_TICKS = 20;
	private static final int MIN_REQUEST_INTERVAL_TICKS = 5;

	// Nether colours (ARGB): biomes by NetherMap index, lava drawn partly see-through on top, structures filled with an outline
	private static final int[] NETHER_BIOME_COLORS = {0, 0xFF7F3A34, 0xFFB8312F, 0xFF2A8A80, 0xFF6A5546, 0xFF55555E, 0xFF7E6A86};
	private static final int LAVA_COLOR = 0xFFFF8C1A;
	private static final float LAVA_OPACITY = 0.55f;
	private static final float BIOME_EDGE_SHADE = 0.7f;
	private static final int[] STRUCTURE_FILL = {0, 0xFF3A1C2A, 0xFF2D2A30, 0xFF4B2A7A, 0xFF4A4A4A};
	private static final int[] STRUCTURE_OUTLINE = {0, 0xFF12080D, 0xFFE6B530, 0xFFB070FF, 0xFF1A1A1A};
	private static final String[] NETHER_BIOME_KEYS = {"", "biome.minecraft.nether_wastes", "biome.minecraft.crimson_forest",
			"biome.minecraft.warped_forest", "biome.minecraft.soul_sand_valley", "biome.minecraft.basalt_deltas",
			"screen.progressive_adventure.journal.region.other_biome"};
	private static final String[] STRUCTURE_KEYS = {"", "fortress", "bastion", "ruined_portal", "other"};

	/** Per map id (Journals.MAP_OVERWORLD / MAP_NETHER): chunks received this connection. */
	private static final Long2ObjectMap<byte[]>[] CHUNKS = newChunkMaps();
	private static List<JournalMarkersPayload.Marker> markers = List.of();
	private static int markersMap = -1;
	/** Goes up with every map update, so textures know to redraw. */
	private static int changes;

	private static int ticks;
	private static int lastRequestTick = -100;
	private static int[] lastRequestArea = new int[0];

	private static DynamicTexture heldTexture;
	private static int heldX = Integer.MIN_VALUE;
	private static int heldZ = Integer.MIN_VALUE;
	private static int heldChanges = -1;
	private static int heldMap = -1;

	private JournalClient() {
	}

	public static void init() {
		ExplorersJournalItem.openScreen = () -> Minecraft.getInstance().gui.setScreen(new JournalScreen());
		ClientPlayNetworking.registerGlobalReceiver(JournalMapPayload.TYPE, (payload, context) -> {
			if (payload.map() < 0 || payload.map() >= CHUNKS.length) {
				return;
			}
			for (JournalMapPayload.Chunk chunk : payload.chunks()) {
				CHUNKS[payload.map()].put(chunk.pos(), chunk.colors());
			}
			changes++;
		});
		ClientPlayNetworking.registerGlobalReceiver(JournalMarkersPayload.TYPE, (payload, context) -> {
			markers = List.copyOf(payload.markers());
			markersMap = payload.map();
		});
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
			for (Long2ObjectMap<byte[]> chunks : CHUNKS) {
				chunks.clear();
			}
			markers = List.of();
			markersMap = -1;
			changes++;
			lastRequestTick = -100;
			if (heldTexture != null) {
				client.getTextureManager().release(HELD_TEXTURE);
				heldTexture = null;
			}
		});
	}

	@SuppressWarnings("unchecked")
	private static Long2ObjectMap<byte[]>[] newChunkMaps() {
		return new Long2ObjectMap[] {new Long2ObjectOpenHashMap<byte[]>(), new Long2ObjectOpenHashMap<byte[]>()};
	}

	/** Map id of the world the player is in, or -1 where the journal doesn't draw (the End). */
	public static int mapOf(Player player) {
		return Journals.mapId(player.level().dimension());
	}

	/** Every client tick: while a journal is in your hand, keep the area around you up to date. */
	public static void tick(Minecraft minecraft) {
		ticks++;
		LocalPlayer player = minecraft.player;
		if (player != null && minecraft.gui.screen() == null && isHoldingJournal(player) && mapOf(player) >= 0) {
			int radius = HELD_BLOCKS / 32 + 1;
			ChunkPos chunk = player.chunkPosition();
			request(chunk.x() - radius, chunk.z() - radius, chunk.x() + radius, chunk.z() + radius);
		}
	}

	/** Asks for this area (in chunks): right away when it's a new area, otherwise once a second. */
	public static void request(int minChunkX, int minChunkZ, int maxChunkX, int maxChunkZ) {
		int[] area = {minChunkX, minChunkZ, maxChunkX, maxChunkZ};
		int since = ticks - lastRequestTick;
		if (since < MIN_REQUEST_INTERVAL_TICKS || (Arrays.equals(area, lastRequestArea) && since < REQUEST_INTERVAL_TICKS)) {
			return;
		}
		lastRequestTick = ticks;
		lastRequestArea = area;
		ClientPlayNetworking.send(new JournalMapRequestPayload(minChunkX, minChunkZ, maxChunkX, maxChunkZ));
	}

	/** Pixels of a drawn chunk of this map, or null. */
	public static byte[] chunk(int map, long pos) {
		return map < 0 ? null : CHUNKS[map].get(pos);
	}

	public static int changes() {
		return changes;
	}

	/** The markers of this map (empty until the server sent that map's markers, e.g. right after changing worlds). */
	public static List<JournalMarkersPayload.Marker> markers(int map) {
		return map >= 0 && map == markersMap ? markers : List.of();
	}

	/** The pixel of the block at x, z on this map, or 0 when it isn't drawn. */
	private static byte pixel(int map, int x, int z) {
		byte[] chunk = CHUNKS[map].get(ChunkPos.pack(x >> 4, z >> 4));
		return chunk == null ? 0 : chunk[(z & 15) * 16 + (x & 15)];
	}

	/**
	 * Paints a map into an image: texel (x, y) shows the block at (minX + x * step, minZ + y * step).
	 * Undrawn land stays transparent, so the paper shows through.
	 */
	public static void paint(NativeImage image, int map, int width, int height, int minX, int minZ, int step) {
		if (map == Journals.MAP_NETHER) {
			paintNether(image, width, height, minX, minZ, step);
			return;
		}
		for (int y = 0; y < height; y++) {
			int worldZ = minZ + y * step;
			for (int x = 0; x < width; x++) {
				byte pixel = map < 0 ? 0 : pixel(map, minX + x * step, worldZ);
				image.setPixel(x, y, pixel == 0 ? 0 : MapColor.getColorFromPackedId(pixel));
			}
		}
	}

	/** Nether pixels: biome colour, darker where biomes meet, lava on top, structures with an outline on top of all. */
	private static void paintNether(NativeImage image, int width, int height, int minX, int minZ, int step) {
		// One look-up per texel, with a one-texel frame for the neighbours
		byte[][] grid = new byte[height + 2][width + 2];
		for (int y = 0; y < height + 2; y++) {
			for (int x = 0; x < width + 2; x++) {
				grid[y][x] = pixel(Journals.MAP_NETHER, minX + (x - 1) * step, minZ + (y - 1) * step);
			}
		}
		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++) {
				byte pixel = grid[y + 1][x + 1];
				if (pixel == 0) {
					image.setPixel(x, y, 0);
					continue;
				}
				int biome = NetherMap.biome(pixel);
				int color = NETHER_BIOME_COLORS[biome];
				byte north = grid[y][x + 1];
				byte west = grid[y + 1][x];
				if ((north != 0 && NetherMap.biome(north) != biome) || (west != 0 && NetherMap.biome(west) != biome)) {
					color = ARGB.scaleRGB(color, BIOME_EDGE_SHADE);
				}
				if (NetherMap.lava(pixel)) {
					color = ARGB.srgbLerp(LAVA_OPACITY, color, LAVA_COLOR);
				}
				int structure = NetherMap.structure(pixel);
				if (structure != NetherMap.STRUCTURE_NONE && structure < STRUCTURE_FILL.length) {
					boolean edge = NetherMap.structure(north) != structure || NetherMap.structure(west) != structure
							|| NetherMap.structure(grid[y + 2][x + 1]) != structure || NetherMap.structure(grid[y + 1][x + 2]) != structure;
					color = edge ? STRUCTURE_OUTLINE[structure] : STRUCTURE_FILL[structure];
				}
				image.setPixel(x, y, color);
			}
		}
	}

	/** What the Nether map shows at this block, for the journal screen's tooltip: structure, lava or biome; null if not drawn. */
	public static Component netherRegion(int x, int z) {
		byte pixel = pixel(Journals.MAP_NETHER, x, z);
		if (pixel == 0) {
			return null;
		}
		int structure = NetherMap.structure(pixel);
		if (structure != NetherMap.STRUCTURE_NONE && structure < STRUCTURE_KEYS.length) {
			return Component.translatable("screen.progressive_adventure.journal.region." + STRUCTURE_KEYS[structure]);
		}
		if (NetherMap.lava(pixel)) {
			return Component.translatable("screen.progressive_adventure.journal.region.lava");
		}
		return Component.translatable(NETHER_BIOME_KEYS[NetherMap.biome(pixel)]);
	}

	/** The texture of the map in your hand, centred on you, redrawn when you move a block or the map changes. */
	public static Identifier heldTexture(Player player) {
		Minecraft minecraft = Minecraft.getInstance();
		if (heldTexture == null) {
			heldTexture = new DynamicTexture(() -> "Explorer's Journal (held)", HELD_BLOCKS, HELD_BLOCKS, true);
			minecraft.getTextureManager().register(HELD_TEXTURE, heldTexture);
			heldChanges = -1;
		}
		int x = Mth.floor(player.getX());
		int z = Mth.floor(player.getZ());
		int map = mapOf(player);
		if (x != heldX || z != heldZ || changes != heldChanges || map != heldMap) {
			heldX = x;
			heldZ = z;
			heldChanges = changes;
			heldMap = map;
			paint(heldTexture.getPixels(), map, HELD_BLOCKS, HELD_BLOCKS, x - HELD_BLOCKS / 2, z - HELD_BLOCKS / 2, 1);
			heldTexture.upload();
		}
		return HELD_TEXTURE;
	}

	public static boolean isHoldingJournal(Player player) {
		return player.getMainHandItem().is(JournalContent.EXPLORERS_JOURNAL) || player.getOffhandItem().is(JournalContent.EXPLORERS_JOURNAL);
	}

	/** With a compass in your inventory, the map shows which way you're looking. */
	public static boolean hasCompass(Player player) {
		Inventory inventory = player.getInventory();
		for (int i = 0; i < inventory.getContainerSize(); i++) {
			if (inventory.getItem(i).is(Items.COMPASS)) {
				return true;
			}
		}
		return false;
	}

	/** The journal that draws: the first one in the inventory, like on the server. */
	public static ItemStack firstJournal(Player player) {
		Inventory inventory = player.getInventory();
		for (int i = 0; i < inventory.getContainerSize(); i++) {
			ItemStack stack = inventory.getItem(i);
			if (stack.is(JournalContent.EXPLORERS_JOURNAL)) {
				return stack;
			}
		}
		return ItemStack.EMPTY;
	}

	/** A vanilla map decoration sprite, e.g. "player" or "red_banner". */
	public static TextureAtlasSprite sprite(String name) {
		return Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.MAP_DECORATIONS)
				.getSprite(Identifier.withDefaultNamespace(name));
	}

	/** Sprite for a marker from the server. */
	public static String spriteOf(JournalMarkersPayload.Marker marker) {
		return switch (marker.kind()) {
			case JournalMarkersPayload.KIND_WAYPOINT -> "blue_marker";
			case JournalMarkersPayload.KIND_BED -> "red_marker";
			default -> marker.icon();
		};
	}

	/** Vanilla's 16-step map rotation for a yaw, as its maps compute it for players. */
	public static byte mapRotation(float yaw) {
		return (byte) ((yaw < 0 ? yaw - 8 : yaw + 8) * 16.0 / 360.0);
	}
}
