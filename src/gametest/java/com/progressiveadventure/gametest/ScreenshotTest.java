package com.progressiveadventure.gametest;

import com.mojang.blaze3d.platform.InputConstants;
import com.progressiveadventure.ProgressiveAdventure;
import com.progressiveadventure.client.screen.AdventureScreen;
import com.progressiveadventure.client.screen.JournalScreen;
import com.progressiveadventure.client.screen.WaypointListScreen;
import com.progressiveadventure.config.PamConfig;
import com.progressiveadventure.data.PamAttachments;
import com.progressiveadventure.data.PlayerProgress;
import com.progressiveadventure.journal.Journals;
import com.progressiveadventure.skill.Skill;
import com.progressiveadventure.skill.Skills;
import com.progressiveadventure.waypoint.Waypoints;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;

import net.minecraft.client.InactivityFpsLimit;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.levelgen.structure.Structure;

import org.apache.commons.lang3.function.FailableConsumer;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;

/**
 * "Robot player": plays through some scenes in a normal world (always the same seed) and takes the pictures used in
 * docs/screenshots. Everything shown is the real game; only the player's progress is set with commands.
 */
public class ScreenshotTest implements FabricClientGameTest {
	private static final String SEED = "pam";
	private static final int WIDTH = 1920;
	private static final int HEIGHT = 1080;
	private static final int GUI_SCALE = 4;

	private ClientGameTestContext context;
	private TestSingleplayerContext world;
	private BlockPos village;

	@Override
	public void runTest(ClientGameTestContext context) {
		this.context = context;
		// Play in a small window (faster); the GUI scale halves along. shoot() makes it big
		windowSize(2);
		context.runOnClient(mc -> {
			mc.options.renderDistance().set(10);
			mc.options.bobView().set(false);
			mc.options.enableVsync().set(false);
			// Nobody touches the mouse, but the game shouldn't slow down
			mc.options.inactivityFpsLimit().set(InactivityFpsLimit.MINIMIZED);
		});
		try (TestSingleplayerContext world = context.worldBuilder().setUseConsistentSettings(false).adjustSettings(settings -> {
			settings.setSeed(SEED);
			settings.setAllowCommands(true);
		}).create()) {
			this.world = world;
			waitForLand();
			run("time set 2000");
			run("weather clear");
			run("gamerule advance_time false");
			run("gamerule advance_weather false");
			run("gamerule spawn_mobs false");
			run("gamerule send_command_feedback false");
			village = locate(Level.OVERWORLD, BuiltinStructures.VILLAGE_PLAINS);

			part("early", this::earlyGame);
			growStronger();
			part("elite", this::elite);
			part("screens", this::adventureScreen);
			part("journal", this::journal);
			part("nether", this::netherJournal);
		}
	}

	/** To run only some parts: SHOTS=elite,screens ./gradlew runClientGameTest */
	private static void part(String name, Runnable scene) {
		String only = System.getenv("SHOTS");
		if (only == null || List.of(only.split(",")).contains(name)) {
			long start = System.currentTimeMillis();
			scene.run();
			ProgressiveAdventure.LOGGER.info("SHOTS {} took {} ms", name, System.currentTimeMillis() - start);
		}
	}

	// --- Scenes ---

	private void earlyGame() {
		goTo(village.getX() - 30, village.getZ() - 30, -45, 10);
		run("gamemode survival @p");
		run("item replace entity @p hotbar.0 with wooden_sword");
		run("item replace entity @p hotbar.1 with wooden_axe");
		run("item replace entity @p hotbar.2 with bread 3");
		run("item replace entity @p hotbar.3 with torch 12");
		run("clear @p recovery_compass");
		context.waitTicks(10);
		clearMessages();

		grant("gourmet/first_food");
		context.waitTicks(20);
		shoot("milestone");
		clearMessages();

		run("item replace entity @p weapon.mainhand with wooden_axe");
		context.waitTicks(50);
		run("pam skill woodcutting 5 @p");
		context.waitTicks(8);
		shoot("level_up");
		clearMessages();

		// A hit on a weak pig
		run("item replace entity @p weapon.mainhand with wooden_sword");
		run("execute as @p at @s run summon pig ^ ^ ^2.2 {Health:1f,NoAI:1b,Rotation:[100f,0f]}");
		context.waitTicks(20);
		context.getInput().lookAt(-45, 35);
		context.waitTicks(5);
		run("execute as @p run damage @e[type=pig,limit=1,sort=nearest] 10 player_attack by @s");
		context.waitTicks(10);
		shoot("new_bestiary_entry");
		clearMessages();
	}

	/** The progress of someone who has played for a while. */
	private void growStronger() {
		run("gamemode creative @p");
		for (String advancement : List.of("gourmet/first_food", "gourmet/foods_3", "gourmet/foods_8", "survivor/first_night", "survivor/iron_armor",
				"farmer/crops_3", "farmer/breed_5", "explorer/find_village", "explorer/walk_5", "explorer/walk_25", "explorer/biomes_5",
				"explorer/biomes_15", "explorer/mineshaft", "explorer/ruined_portal", "explorer/shipwreck", "explorer/journal", "explorer/first_marker",
				"explorer/waypoint", "hunter/mob_types_5", "hunter/mob_types_15", "hunter/elite", "challenges/two_for_one", "challenges/brave",
				"skills/mining_15", "skills/mining_30", "skills/woodcutting_15", "skills/farming_15", "skills/melee_15")) {
			grant(advancement);
		}
		for (String advancement : List.of("story/mine_stone", "story/upgrade_tools", "story/smelt_iron", "story/iron_tools", "story/obtain_armor",
				"story/mine_diamond", "story/lava_bucket", "story/form_obsidian", "story/enter_the_nether", "adventure/kill_a_mob",
				"adventure/sleep_in_bed", "adventure/trade", "adventure/shoot_arrow", "husbandry/plant_seed", "husbandry/breed_an_animal",
				"husbandry/tame_an_animal", "husbandry/fishy_business")) {
			run("advancement grant @p only minecraft:" + advancement);
		}
		skill("mining", 34);
		skill("woodcutting", 27);
		skill("digging", 18);
		skill("farming", 22);
		skill("melee", 25);
		skill("archery", 14);
		skill("fishing", 9);
		String[] kills = {"zombie", "112", "skeleton", "64", "creeper", "31", "spider", "45", "enderman", "6", "husk", "3", "drowned", "17", "witch", "2",
				"slime", "12", "zombie_villager", "9", "cave_spider", "8", "piglin", "14", "zombified_piglin", "5", "blaze", "4", "ghast", "1", "magma_cube", "7",
				"cow", "38", "pig", "26", "chicken", "41", "sheep", "19", "rabbit", "4", "cod", "15", "salmon", "11", "squid", "3"};
		for (int i = 0; i < kills.length; i += 2) {
			run("pam kills minecraft:%s %s @p".formatted(kills[i], kills[i + 1]).replace("minecraft:", ""));
		}
		world.getServer().runOnServer(server -> {
			ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
			PlayerProgress progress = PamAttachments.progress(player);
			for (String perk : List.of("sturdy_pickaxe_1", "prospector_1", "ore_sense", "vein_miner", "sturdy_axe_1", "timber", "replant", "light_step",
					"fleet_foot_1", "soft_landing", "step_up", "sure_feet", "bonus_heart_1", "steady_hand_1", "sturdy_weapon_1", "tough_hide_1")) {
				progress = progress.withPerk(perk);
			}
			for (String food : List.of("bread", "apple", "cooked_beef", "cooked_chicken", "baked_potato", "carrot", "cookie", "melon_slice", "pumpkin_pie")) {
				progress = progress.withFood("minecraft:" + food);
			}
			// Skill bars that are partly filled
			int part = 2;
			for (Skill skill : Skill.values()) {
				int level = Skills.level(progress.xpOf(skill.id));
				progress = progress.withSkillXp(skill.id, (Skills.xpForLevel(level + 1) - Skills.xpForLevel(level)) * part / 10);
				part = (part + 3) % 10;
			}
			progress = progress.withEliteKill("minecraft:zombie", "swift").withEliteKill("minecraft:zombie", "blazing");
			PamAttachments.setProgress(player, progress);
		});
		run("clear @p");
		run("item replace entity @p armor.head with iron_helmet");
		run("item replace entity @p armor.chest with iron_chestplate");
		run("item replace entity @p armor.legs with iron_leggings");
		run("item replace entity @p armor.feet with iron_boots");
		run("item replace entity @p hotbar.0 with diamond_sword");
		run("item replace entity @p hotbar.1 with iron_pickaxe");
		run("item replace entity @p hotbar.2 with iron_axe");
		run("item replace entity @p hotbar.3 with bow");
		run("item replace entity @p hotbar.4 with cooked_beef 24");
		run("item replace entity @p hotbar.5 with torch 48");
		run("xp set @p 24 levels");
		context.waitTicks(10);
		run("effect give @p instant_health 1 10 true");
		run("effect give @p saturation 5 10 true");
		context.waitTicks(20);
		clearMessages();
	}

	private void elite() {
		run("time set 12100");
		goTo(village.getX() - 30, village.getZ() - 30, -45, 0);
		run("gamemode survival @p");
		run("item replace entity @p weapon.mainhand with diamond_sword");
		run("execute as @p at @s run pam elite zombie blazing");
		run("execute as @e[type=zombie] run data merge entity @s {NoAI:1b}");
		run("item replace entity @e[type=zombie] armor.head with iron_helmet"); // no burning in the evening light
		context.waitTicks(40);
		shoot("elite_zombie");
		run("kill @e[type=zombie]");
		run("gamemode creative @p");
		run("time set 2000");
		run("kill @e[type=item]");
	}

	private void adventureScreen() {
		goTo(village.getX() - 30, village.getZ() - 30, -45, 10);
		context.waitTicks(100);
		context.setScreen(AdventureScreen::new);
		away();
		shoot("character");

		context.clickScreenButton("screen.progressive_adventure.tab.perks");
		away();
		shoot("perks_mining");
		// The Movement tile: 11th category, two per row (see PerksTab)
		click(75 + 8 + 10, 10 + 30 + 22 + 5 * 22 + 10);
		away();
		shoot("perks_movement", 264, 174);

		context.clickScreenButton("screen.progressive_adventure.tab.bestiary");
		away();
		shoot("bestiary", 279, 110);
		openBestiaryPage(EntityTypes.ZOMBIE);
		context.waitTicks(30);
		away();
		shoot("bestiary_zombie");

		context.clickScreenButton("screen.progressive_adventure.tab.achievements");
		context.waitTicks(30);
		away();
		shoot("achievements");
		context.setScreen(() -> null);
	}

	private void journal() {
		// Walk around the village so the journal draws it
		run("item replace entity @p weapon.mainhand with progressive_adventure:explorers_journal");
		run("item replace entity @p hotbar.8 with compass");
		explore(village, 160);

		// Four stones, turned on the way a player does it
		waypoint("Old Mine", village.getX() + 150, village.getZ() - 70);
		waypoint("Forest Camp", village.getX() - 170, village.getZ() + 40);
		waypoint("Lookout", village.getX() + 60, village.getZ() + 95);
		BlockPos home = waypoint("Home", village.getX() - 22, village.getZ() - 22);
		marker("Cool cave", village.getX() - 90, village.getZ() - 60, "red_banner");
		marker("Horses!", village.getX() + 90, village.getZ() + 30, "yellow_banner");
		marker("Dig here", village.getX() - 60, village.getZ() + 70, "target_x");

		run("item replace entity @p weapon.mainhand with diamond_sword");
		goTo(home.getX() - 3, home.getZ() - 2, -56, 22);
		context.waitTicks(20);
		clearMessages();
		shoot("waypoint_stone");
		run("gamemode survival @p"); // creative players don't pay, so they see no prices
		context.waitTicks(5);
		world.getServer().runOnServer(server -> {
			ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
			Waypoints.onUse(player, player.level(), home, player.level().getBlockState(home));
		});
		context.waitForScreen(WaypointListScreen.class);
		away();
		shoot("waypoint_travel");
		context.setScreen(() -> null);

		goTo(village.getX() - 30, village.getZ() - 30, -45, 5);
		run("item replace entity @p weapon.mainhand with progressive_adventure:explorers_journal");
		context.waitTicks(40);
		shoot("journal_in_hand");
		context.getInput().lookAt(-45, 65);
		context.waitTicks(20);
		shoot("journal_in_hand_down");

		context.setScreen(JournalScreen::new);
		openJournalZoom(1);
		shoot("journal_map");
		context.setScreen(() -> null);
	}

	private void netherJournal() {
		BlockPos fortress = locate(Level.NETHER, BuiltinStructures.FORTRESS);
		run("item replace entity @p weapon.mainhand with progressive_adventure:explorers_journal");
		run("item replace entity @p hotbar.8 with compass");
		run("execute in the_nether run tp @p %d 100 %d".formatted(fortress.getX(), fortress.getZ()));
		waitForLand();
		explore(fortress, 100);
		context.setScreen(JournalScreen::new);
		openJournalZoom(1);
		shoot("journal_nether", 194, 95);
		context.setScreen(() -> null);
	}

	// --- Helpers ---

	/** Visits a few spots around the middle, so the journal draws them. Draws wider than a real journal, to save time. */
	private void explore(BlockPos middle, int height) {
		int radius = PamConfig.get().journalDrawRadius;
		PamConfig.get().journalDrawRadius = 6;
		for (int[] spot : new int[][] {{-165, 15}, {165, -15}, {0, 5}}) {
			run("execute as @p at @s run tp @s %d %d %d".formatted(middle.getX() + spot[0], height, middle.getZ() + spot[1]));
			context.runOnClient(mc -> mc.player.getAbilities().flying = true);
			waitForLand();
			context.waitTicks(25);
		}
		PamConfig.get().journalDrawRadius = radius;
	}

	/** Puts a stone on the ground, stands next to it and names it. */
	private BlockPos waypoint(String name, int x, int z) {
		run("tp @p %d 200 %d".formatted(x, z));
		waitForLand();
		context.waitTicks(20);
		BlockPos pos = ground(x, z);
		run("setblock %d %d %d progressive_adventure:waypoint_stone".formatted(pos.getX(), pos.getY(), pos.getZ()));
		run("tp @p %d %d %d".formatted(x + 1, pos.getY() + 1, z));
		context.waitTicks(10);
		world.getServer().runOnServer(server -> Waypoints.onName(server.getPlayerList().getPlayers().getFirst(), pos, name));
		context.waitTicks(5);
		check(onServer(player -> Waypoints.at(player.level().getServer(), Level.OVERWORLD, pos).isPresent()), "waypoint " + name);
		return pos;
	}

	private void marker(String name, int x, int z, String icon) {
		world.getServer().runOnServer(server -> Journals.onMarkerEdit(server.getPlayerList().getPlayers().getFirst(), false, new UUID(0, 0), x, z, name, icon));
	}

	/** Sets the zoom (see JournalScreen.ZOOMS) and waits for the map to arrive. */
	private void openJournalZoom(int zoom) {
		peek(mc -> {
			Field field = JournalScreen.class.getDeclaredField("zoom");
			field.setAccessible(true);
			field.setInt(null, zoom);
		});
		away();
		context.waitTicks(30);
	}

	private void openBestiaryPage(EntityType<?> type) {
		peek(mc -> {
			Field tabs = AdventureScreen.class.getDeclaredField("tabs");
			tabs.setAccessible(true);
			Object bestiary = ((List<?>) tabs.get(mc.gui.screen())).get(2);
			Field entriesField = bestiary.getClass().getDeclaredField("entries");
			entriesField.setAccessible(true);
			List<?> entries = (List<?>) entriesField.get(bestiary);
			for (int i = 0; i < entries.size(); i++) {
				Method typeOf = entries.get(i).getClass().getDeclaredMethod("type");
				typeOf.setAccessible(true);
				if (typeOf.invoke(entries.get(i)) == type) {
					Method select = bestiary.getClass().getDeclaredMethod("select", int.class);
					select.setAccessible(true);
					select.invoke(bestiary, i);
					return;
				}
			}
			throw new AssertionError("Not in the bestiary: " + type);
		});
	}

	/** Uses private fields of our screens. */
	private void peek(FailableConsumer<Minecraft, ReflectiveOperationException> action) {
		try {
			context.runOnClient(action);
		} catch (ReflectiveOperationException e) {
			throw new AssertionError(e);
		}
	}

	/** Stands on the ground at (x, z). */
	private void goTo(int x, int z, float yaw, float pitch) {
		run("gamemode creative @p"); // no falling to death while the land loads
		run("execute in overworld run tp @p %d 200 %d".formatted(x, z));
		context.waitTicks(5);
		waitForLand();
		BlockPos pos = ground(x, z);
		run("tp @p %d.5 %d %d.5 %s %s".formatted(pos.getX(), pos.getY(), pos.getZ(), yaw, pitch));
		context.waitTicks(20);
		context.waitTicks(30);
	}

	private BlockPos ground(int x, int z) {
		return onServer(player -> player.level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z)));
	}

	private BlockPos locate(ResourceKey<Level> dimension, ResourceKey<Structure> structure) {
		return world.getServer().computeOnServer(server -> {
			ServerLevel level = server.getLevel(dimension);
			var holder = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).getOrThrow(structure);
			var found = level.getChunkSource().getGenerator().findNearestMapStructure(level, HolderSet.direct(holder), BlockPos.ZERO, 100, false);
			check(found != null, "found " + structure.identifier());
			return found.getFirst();
		});
	}

	private void grant(String advancement) {
		run("advancement grant @p only progressive_adventure:" + advancement);
	}

	private void skill(String skill, int level) {
		run("pam skill %s %d @p".formatted(skill, level));
	}

	/** Waits until the land close by has arrived on the client. */
	private void waitForLand() {
		context.waitTicks(5);
		context.waitFor(mc -> {
			ChunkPos middle = mc.player.chunkPosition();
			for (int x = -7; x <= 7; x++) {
				for (int z = -7; z <= 7; z++) {
					if (mc.level.getChunkSource().getChunk(middle.x() + x, middle.z() + z, ChunkStatus.FULL, false) == null) {
						return false;
					}
				}
			}
			return true;
		}, 1200);
	}

	private void clearMessages() {
		context.runOnClient(mc -> {
			mc.gui.toastManager().clear();
			mc.gui.hud.getChat().clearMessages(false);
			mc.gui.hud.setOverlayMessage(Component.empty(), false);
		});
		context.waitTicks(2);
	}

	/** Mouse in a corner, so nothing is hovered. */
	private void away() {
		context.getInput().setCursorPos(2, 2);
		context.waitTicks(5);
	}

	private void click(int guiX, int guiY) {
		context.getInput().setCursorPos(guiX * GUI_SCALE / 2.0, guiY * GUI_SCALE / 2.0);
		context.waitTicks(2);
		context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
		context.waitTicks(2);
	}

	/** The window and the interface get the same factor smaller, so everything stays in its place. */
	private void windowSize(int divisor) {
		context.getInput().resizeWindow(WIDTH / divisor, HEIGHT / divisor);
		context.runOnClient(mc -> mc.options.guiScale().set(GUI_SCALE / divisor));
		context.waitTicks(1);
	}

	private void shoot(String name) {
		shoot(name, 1, 1);
	}

	/** Takes a picture with the mouse at this spot (in interface pixels, 480x270), to show a tooltip. */
	private void shoot(String name, int mouseX, int mouseY) {
		// Menus only fit the picture when the window really has that size
		windowSize(1);
		context.getInput().setCursorPos(mouseX * GUI_SCALE, mouseY * GUI_SCALE);
		context.waitTicks(4);
		context.takeScreenshot(TestScreenshotOptions.of(name).disableCounterPrefix());
		windowSize(2);
		context.waitTicks(1);
	}

	private void run(String command) {
		world.getServer().runCommand(command);
	}

	private <T> T onServer(Function<ServerPlayer, T> function) {
		return world.getServer().computeOnServer(server -> function.apply(server.getPlayerList().getPlayers().getFirst()));
	}

	private static void check(boolean ok, String what) {
		if (!ok) {
			throw new AssertionError("Check failed: " + what);
		}
	}
}
