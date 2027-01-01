package com.progressiveadventure.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.progressiveadventure.ProgressiveAdventure;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * All balance numbers. config/progressive_adventure.json only holds the settings someone changed (overrides); every
 * other setting uses the default below, so balance changes in a mod update reach everyone who didn't change that
 * setting. A list or record setting is replaced as a whole. config/progressive_adventure.defaults.json lists all
 * settings with their defaults as a reference; it's rewritten on every start and never read.
 */
public class PamConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve(ProgressiveAdventure.MOD_ID + ".json");
	private static final Path DEFAULTS_PATH = FabricLoader.getInstance().getConfigDir().resolve(ProgressiveAdventure.MOD_ID + ".defaults.json");

	private static PamConfig instance = new PamConfig();

	// Vitality
	public int startingHearts = 5;
	public int maxHearts = 20;

	// Metabolism: index = stomach level. Values past the end reuse the last entry.
	// 8 entries: levels 0-7, one per stomach milestone (see Milestones)
	public List<Double> stomachExhaustionMultipliers = List.of(1.5, 1.35, 1.2, 1.0, 0.9, 0.8, 0.7, 0.6);
	public List<Double> stomachSaturationMultipliers = List.of(0.6, 0.7, 0.8, 1.0, 1.1, 1.2, 1.3, 1.4);

	// Proficiency: level = floor(sqrt(xp / xpPerLevelFactor));
	// speed bonus = minSpeedBonus + (maxSpeedBonus - minSpeedBonus) * (1 - e^(-level / speedBonusCurve))
	public double xpPerLevelFactor = 4.0;
	public double minSpeedBonus = -0.2;
	public double maxSpeedBonus = 0.6;
	public double speedBonusCurve = 15.0;
	// Tool skill xp per block: rarer ores give more. Keys are a block id or a block tag ("#c:ores/iron"); a block id
	// wins over a tag. Ores in none of these (other mods) give oreXp, other blocks 1. Deepslate and obsidian are slow
	// to mine (obsidian is remembered when placed, so no place/break loops).
	public Map<String, Integer> miningXpByBlock = Map.ofEntries(
			Map.entry("minecraft:deepslate", 2),
			Map.entry("minecraft:obsidian", 10),
			Map.entry("minecraft:crying_obsidian", 10),
			Map.entry("#c:ores/coal", 3),
			Map.entry("#c:ores/copper", 3),
			Map.entry("#c:ores/quartz", 3),
			Map.entry("minecraft:nether_gold_ore", 3),
			Map.entry("#c:ores/iron", 5),
			Map.entry("#c:ores/redstone", 5),
			Map.entry("#c:ores/lapis", 5),
			Map.entry("#c:ores/gold", 8),
			Map.entry("#c:ores/emerald", 10),
			Map.entry("#c:ores/diamond", 12),
			Map.entry("#c:ores/netherite_scrap", 20));
	public int oreXp = 3;

	// Farming: extra harvest chance uses the same curve as speedBonusCurve, but starts at 0
	public double farmingMaxHarvestBonus = 0.5;
	public int melonPumpkinXp = 2;
	public int breedingXp = 5;

	// Archery: draw speed bonus uses the same curve as speedBonusCurve, but starts at 0. Xp only for arrows a
	// player shot that hit a mob (not players or armor stands); a kill gives archeryKillXp on top.
	public double archeryMaxDrawBonus = 0.5;
	public int archeryHitXp = 3;
	public int archeryKillXp = 2;

	// Fishing: bite speed bonus uses the same curve as speedBonusCurve, but starts at 0 (+50% = two thirds of the
	// wait). Xp per catch: treasure, else fish, else junk.
	public double fishingMaxBiteBonus = 0.6;
	public int fishingFishXp = 4;
	public int fishingJunkXp = 2;
	public int fishingTreasureXp = 10;

	// Melee: attack speed bonus (how fast the attack cooldown fills) uses the same curve as speedBonusCurve, but
	// starts at 0. Xp for hits on a mob dealing at least meleeMinHitDamage (so spam-clicked weak hits give nothing);
	// a kill gives meleeHitXp + meleeKillXp.
	public double meleeMaxAttackSpeedBonus = 0.3;
	public int meleeHitXp = 1;
	public int meleeKillXp = 3;
	public float meleeMinHitDamage = 2f;

	// Bestiary: damage modifier per kill threshold, sorted by kills
	public List<FamiliarityTier> familiarityTiers = List.of(
			new FamiliarityTier(0, -0.15, "unknown"),
			new FamiliarityTier(1, -0.10, "unfamiliar"),
			new FamiliarityTier(3, -0.05, "unfamiliar"),
			new FamiliarityTier(5, 0.0, "known"),
			new FamiliarityTier(15, 0.05, "familiar"),
			new FamiliarityTier(30, 0.10, "familiar"),
			new FamiliarityTier(60, 0.15, "familiar"),
			new FamiliarityTier(100, 0.20, "expert"),
			new FamiliarityTier(200, 0.30, "master"),
			new FamiliarityTier(500, 0.35, "master"));
	// Master (tier label "master"): chance that a mob's normal loot drops a second time when you get the kill
	public double masterDoubleLootChance = 0.5;
	// Players who hurt a mob during the fight also get the bestiary kill (not only the one who landed the last hit);
	// on an elite also Elite Slayer and, with it, their guaranteed first shard
	public boolean assistKills = true;

	// Perks: points per completed advancement by frame
	public int perkPointsTask = 1;
	public int perkPointsGoal = 2;
	public int perkPointsChallenge = 3;

	// Perk effects. Index = perk tier - 1.
	public List<Double> sturdyChances = List.of(0.1, 0.2, 0.3, 0.5, 0.7, 0.8, 0.9);
	// Steady Healing: less exhaustion from natural healing; stacks with the stomach multiplier
	public List<Double> steadyHealingReductions = List.of(0.25, 0.5);
	// Quick Healing: ticks per half heart of natural healing without saturation (vanilla 80)
	public List<Integer> quickHealingIntervalTicks = List.of(60, 40);
	// Deep Reserves: lowest food level (2 = one shank) that still heals without saturation (vanilla 18)
	public int deepReservesMinFood = 8;
	public List<Double> prospectorChances = List.of(0.1, 0.2);
	public int timberMaxLogs = 64;
	// Lumberjack: chopping a log also chops up to this many connected logs (Timber I)
	public int lumberjackMaxLogs = 6;
	// Orchard: chance per natural leaf block you break
	public double orchardAppleChance = 0.05;
	public double orchardGoldenAppleChance = 0.0004;
	// Bird's Nest: chance per natural log you chop with an axe; a nest has 1-2 finds, emeralds are rarer
	public double birdsNestChance = 0.02;
	public double birdsNestEmeraldChance = 0.1;
	// Flint Finder: chance of an extra flint per natural gravel block (vanilla's own 10% still applies)
	public double flintFinderChance = 0.3;
	// Vein Miner: most extra ore blocks mined with one ore
	public int veinMinerMaxBlocks = 16;
	public double archaeologistChance = 0.03;
	public float secondWindHealthThreshold = 6f;
	public int secondWindCooldownSeconds = 120;
	// Way Back: how long the trail to where you died lasts (vanilla removes dropped items after 5 minutes)
	public int wayBackSeconds = 300;
	// Faithful Friend: health (2 = 1 heart) and how long Regeneration II and Resistance IV last when a pet is saved
	public float faithfulFriendHealth = 4f;
	public int faithfulFriendProtectSeconds = 10;
	// Wide Sweep: added to the sweeping damage ratio (vanilla sweep = 1 + ratio x hit damage; Sweeping Edge III adds 0.75)
	public List<Double> wideSweepRatios = List.of(0.25, 0.5);
	// Disarm: chance per sword hit (at least meleeMinHitDamage) that the mob drops the item in its main hand
	public double disarmChance = 0.15;
	// Heavy Swing: knockback strength of a fully charged axe hit (vanilla's sprint knockback adds 0.5) and Slowness II time
	public float heavySwingKnockback = 1.0f;
	public int heavySwingSlownessTicks = 40;
	// Sunder: a fully charged axe hit lowers the mob's armor by this share for sunderSeconds
	public double sunderArmorReduction = 0.5;
	public int sunderSeconds = 5;
	// Shockwave: share of the mace hit (attack damage + vanilla's extra smash damage from the fall) that the hostile
	// mobs around take
	public List<Double> shockwaveDamageRatios = List.of(0.3, 0.65, 1.0);
	// Running Charge: a player on foot counts this much faster for the spear charge (sprint ~5.6 blocks/s; the iron
	// spear knocks riders off from 11)
	public double runningChargeSpeedMultiplier = 1.75;
	// Pinning Jab: Slowness II time for every hostile mob a spear jab hits
	public int pinningJabSlownessTicks = 30;
	// Parry / Deflect: a hit blocked at most parryWindowTicks after the shield starts blocking (the shield itself needs
	// 5 ticks first). Parry sends the hit back to the attacker (at most parryMaxDamage, 8 = 4 hearts) with knockback.
	public int parryWindowTicks = 10;
	public float parryMaxDamage = 8f;
	public double parryKnockback = 0.8;
	public int parryXp = 3;
	public double deflectArrowSpeed = 1.6;
	// Shield Bash: pushes hostile mobs within range in front of you, at most once per cooldown
	public double shieldBashRange = 3.0;
	public double shieldBashKnockback = 1.0;
	public int shieldBashCooldownTicks = 20;
	// Hearty Kill: health healed per hostile mob kill (2 = one heart), at most once per heartyKillCooldownTicks
	public List<Double> heartyKillHeals = List.of(1.0, 2.0, 3.0);
	public int heartyKillCooldownTicks = 20;
	// Loyal Trident: Loyalty level given to thrown tridents without Loyalty (higher returns faster)
	public int loyalTridentLoyalty = 1;
	// Oxygen bonus works like Respiration: each point adds ~15s of air
	public List<Double> deepBreathOxygenBonuses = List.of(1.0, 2.0, 3.0);
	public double softLandingBlocks = 3.0;
	public List<Double> fleetFootSpeedBonuses = List.of(0.05, 0.10, 0.15);
	// Jump strength is 0.42 by default (1.25 blocks); +0.08 jumps about 1.7 blocks, over fences
	public double springStepJumpBonus = 0.08;
	// Step height is 0.6 by default; 1.0 walks up full blocks
	public double stepUpHeightBonus = 0.4;
	// Movement efficiency 1 = soul sand and honey don't slow you down
	public double sureFeetEfficiency = 1.0;
	// Sneaking speed is 0.3 of walking speed by default
	public double sneakyFeetSpeedBonus = 0.2;
	// Shadow Step I: while sneaking, mobs notice you from this share of their normal distance (vanilla sneaking
	// already gives 0.8, this multiplies on top)
	public double shadowStepVisibility = 0.5;
	// Shadow Step II: a mob chasing you gives up when you sneak further away than this, and then can't see you
	// (while you sneak) for this long unless you hit it
	public double shadowStepEscapeDistance = 8.0;
	public int shadowStepForgetSeconds = 10;
	// Water movement efficiency 1 = Depth Strider III
	public List<Double> swimmerEfficiencies = List.of(0.33, 0.66);
	// Submerged mining speed is 0.2 by default; +0.8 = Aqua Affinity
	public double diverMiningBonus = 0.8;
	// Block reach is 4.5 by default
	public double longArmsReachBonus = 1.5;
	public double steadyStanceKnockbackResistance = 0.3;
	// Keen Eye: extra ticks to reel in a bite (vanilla gives 20-40)
	public int keenEyeExtraTicks = 20;
	// Lucky: luck points, like Luck of the Sea levels (more treasure, less junk)
	public double luckyLuck = 2.0;
	// Double Catch: chance that a fish catch gives the fish twice
	public double doubleCatchChance = 0.25;
	// Sunken Riches: chance per catch (open water, or anywhere with Treasure Hunter) of an extra find from the riches
	// list; Sea's Favor raises it and multiplies the time a fish takes to swim up to the hook (vanilla 1-4s)
	public double sunkenRichesChance = 0.08;
	public double seasFavorRichesChance = 0.15;
	public double seasFavorSwimUpMultiplier = 0.5;
	// The riches list: each find picks by weight among the entries of the tiers owned. Item id, "#" + item tag
	// (a random item of the tag), or "map" (Message in a Bottle: a map picked like elite maps, at the player's rank)
	public List<RichesDrop> sunkenRiches = List.of(
			new RichesDrop("minecraft:iron_ingot", 1, 20, 2, 4),
			new RichesDrop("minecraft:emerald", 1, 20, 1, 3),
			new RichesDrop("minecraft:gold_ingot", 1, 15, 1, 3),
			new RichesDrop("minecraft:experience_bottle", 1, 15, 1, 3),
			new RichesDrop("minecraft:glow_ink_sac", 1, 10, 1, 2),
			new RichesDrop("minecraft:amethyst_shard", 2, 10, 2, 4),
			new RichesDrop("map", 2, 6, 1, 1),
			new RichesDrop("minecraft:diamond", 2, 6, 1, 1),
			new RichesDrop("progressive_adventure:waypoint_shard", 2, 4, 1, 1),
			new RichesDrop("#minecraft:creeper_drop_music_discs", 2, 4, 1, 1),
			new RichesDrop("minecraft:heart_of_the_sea", 3, 2, 1, 1),
			new RichesDrop("minecraft:coast_armor_trim_smithing_template", 3, 1, 1, 1),
			new RichesDrop("minecraft:tide_armor_trim_smithing_template", 3, 1, 1, 1),
			new RichesDrop("minecraft:wild_armor_trim_smithing_template", 3, 1, 1, 1),
			new RichesDrop("minecraft:wayfinder_armor_trim_smithing_template", 3, 1, 1, 1),
			new RichesDrop("minecraft:enchanted_golden_apple", 3, 1, 1, 1));
	// Defense perks: share of damage taken away, by tier
	public List<Double> guardDamageReductions = List.of(0.15, 0.30);
	public List<Double> toughHideDamageReductions = List.of(0.10, 0.20);
	// Auras: work on the player, other players and pets within auraRadius. Only the strongest of one kind counts
	public double auraRadius = 16.0;
	public List<Double> tailwindSpeedBonuses = List.of(0.04, 0.07, 0.10);
	// Guardian: share of the damage from mobs taken away (also arrows and explosions), on top of the other Defense perks
	public List<Double> guardianDamageReductions = List.of(0.05, 0.10, 0.15);
	// Warm Hearth: seconds per half heart, once nothing hurt you for warmHearthQuietSeconds
	public List<Integer> warmHearthHealSeconds = List.of(10, 7, 5);
	public int warmHearthQuietSeconds = 8;
	public List<Double> bountifulHarvestChances = List.of(0.1, 0.2);
	public double rancherTwinChance = 0.15;
	public double greenThumbChance = 0.25;
	public List<Double> thriftyQuiverChances = List.of(0.1, 0.2, 0.3);
	public double fireArrowChance = 0.15;
	public double frostArrowChance = 0.15;
	public int frostArrowSlownessSeconds = 3;
	// How long mobs that can freeze stay frozen. Vanilla hurts a frozen mob once every 40 ticks, and a hit in the first 10
	// ticks is lost in the arrow's damage cooldown: 50 ticks is one freeze hit (1.5 damage; x5 for blazes, magma cubes, striders)
	public int frostArrowFreezeTicks = 50;
	public int piercingShotExtraMobs = 1;
	// Steady Aim: a flying arrow turns at most this many degrees per tick toward the hostile mob closest to its
	// path, if that mob is within the cone and range and in sight
	public double steadyAimTurnDegrees = 2.0;
	public double steadyAimConeDegrees = 15.0;
	public double steadyAimRange = 20.0;
	// Ricochet: after hitting a mob, the arrow bounces once to the nearest hostile mob within this range
	public double ricochetRange = 8.0;
	public double ricochetMinSpeed = 1.5;

	// Mob unlocks: an Overworld mob in this list only spawns naturally once the lowest Adventure Rank
	// among players within 128 blocks reaches its rank. Unlisted mobs (zombies, animals, most other mods) always spawn.
	// Mobs of a mod that isn't installed are skipped, so other mods' mobs can be listed safely.
	public boolean mobUnlocksEnabled = true;
	public List<MobUnlock> mobUnlocks = List.of(
			new MobUnlock("skeletons", 10, List.of("minecraft:skeleton", "minecraft:stray", "minecraft:bogged", "minecraft:parched")),
			new MobUnlock("raptors", 15, List.of("jurassic_cages:raptor")),
			new MobUnlock("creepers", 18, List.of("minecraft:creeper")),
			new MobUnlock("spiders", 20, List.of("minecraft:spider", "minecraft:cave_spider")),
			new MobUnlock("drowned", 20, List.of("minecraft:drowned")),
			new MobUnlock("frostbites", 20, List.of("minecraft:frostbite")),
			new MobUnlock("endermen", 30, List.of("minecraft:enderman")),
			new MobUnlock("giant_dinosaurs", 35, List.of("jurassic_cages:trex", "jurassic_cages:spinosaurus", "jurassic_cages:mosasaurus")),
			new MobUnlock("slimes", 40, List.of("minecraft:slime", "minecraft:sulfur_cube")),
			new MobUnlock("witches", 50, List.of("minecraft:witch")),
			new MobUnlock("patrols", 50, List.of("minecraft:pillager")));
	// Chance that a locked mob is replaced by an unlocked one instead of not spawning (0 = fewer mobs early)
	public double lockedMobReplacementChance = 0.0;

	// Elites and mob gear (Overworld natural spawns, by the lowest Adventure Rank among nearby players)
	public boolean elitesEnabled = true;
	public List<String> eliteMobs = List.of("minecraft:zombie", "minecraft:husk", "minecraft:zombie_villager", "minecraft:drowned",
			"minecraft:skeleton", "minecraft:stray", "minecraft:bogged", "minecraft:parched",
			"minecraft:spider", "minecraft:cave_spider", "minecraft:enderman", "minecraft:slime");
	// Elites of a mob type start this many ranks after the type unlocks, then get more common
	public int eliteRankDelay = 5;
	public double eliteChanceStart = 0.02;
	public double eliteChancePerRank = 0.001;
	public double eliteChanceMax = 0.10;
	// Extra health on top of the mob's own: +100% (x2) at Rank 0 -> +200% (x3) at Rank 100
	public Ramp eliteHealth = new Ramp(0, 1.0, 100, 2.0);
	public double eliteDamageBonus = 0.25;
	public double eliteScaleBonus = 0.2;
	// Added to knockback resistance (1.0 = no knockback)
	public double eliteKnockbackResistance = 0.5;
	// Chance for each armor piece and the weapon to drop, rolled on its own (player kills only, with random wear;
	// Looting adds a little)
	public double eliteGearDropChance = 0.2;
	// Elite gear: every armor slot is rolled on its own (at least 1 piece), and every piece and the weapon roll
	// their own material. Material odds are weights per rank; between two rows they shift smoothly.
	public Ramp eliteArmorPieceChance = new Ramp(0, 0.35, 160, 0.95);
	public List<GearWeights> gearMaterialWeights = List.of(
			new GearWeights(0, Map.of("leather", 9.0, "chainmail", 1.0)),
			new GearWeights(15, Map.of("leather", 7.0, "chainmail", 3.0)),
			new GearWeights(30, Map.of("leather", 4.0, "chainmail", 6.0, "iron", 1.0)),
			new GearWeights(60, Map.of("leather", 2.0, "chainmail", 6.0, "iron", 3.0)),
			new GearWeights(90, Map.of("chainmail", 4.0, "iron", 6.0, "diamond", 1.0)),
			new GearWeights(120, Map.of("chainmail", 1.0, "iron", 6.0, "diamond", 4.0)),
			new GearWeights(160, Map.of("iron", 1.0, "diamond", 9.0)));
	// Sword for elite zombies, by the material rolled for it
	public Map<String, String> weaponByMaterial = Map.of(
			"leather", "minecraft:stone_sword", "chainmail", "minecraft:stone_sword",
			"iron", "minecraft:iron_sword", "diamond", "minecraft:diamond_sword");
	public Ramp eliteEnchantChance = new Ramp(30, 0.1, 150, 0.8);
	public Ramp eliteEnchantLevel = new Ramp(30, 5, 150, 30);
	// Normal zombies/skeletons: chance of 1-2 extra armor pieces, on top of vanilla's own. Their material is
	// rolled like an elite's at rank * normalGearRankFactor, so they stay behind the elites.
	public Ramp mobGearChance = new Ramp(10, 0.0, 100, 0.25);
	public double normalGearRankFactor = 0.5;
	public Ramp eliteXpMultiplier = new Ramp(0, 3.0, 100, 6.0);
	public int eliteBestiaryKills = 3;
	// Bonus loot, only when a player kills the elite
	public Ramp eliteEmeraldChance = new Ramp(0, 0.10, 100, 0.5);
	public Ramp eliteEmeraldMaxCount = new Ramp(0, 1, 100, 3);
	public Ramp eliteBookChance = new Ramp(40, 0.05, 100, 0.25);
	public Ramp eliteBookLevel = new Ramp(40, 5, 100, 30);
	public Ramp eliteGoldenAppleChance = new Ramp(80, 0.03, 100, 0.08);
	// Treasure and explorer maps: one roll per elite, then a type by weight among those unlocked at the elite's rank.
	// If no structure is in range, one other type is tried, otherwise nothing drops. A bigger radius finds more but
	// can freeze the server for longer (vanilla: 50 in chests, 100 in cartographer trades).
	public Ramp eliteMapChance = new Ramp(15, 0.05, 100, 0.15);
	public int eliteMapSearchRadiusChunks = 50;
	public List<EliteMapDrop> eliteMaps = List.of(
			new EliteMapDrop("buried_treasure", 15, 4),
			new EliteMapDrop("trial_chambers", 30, 5),
			new EliteMapDrop("ocean_monument", 45, 5),
			new EliteMapDrop("woodland_mansion", 70, 2));
	// Traits for high-rank elites: Swift, Frost, Blazing, Leaping, Summoner
	public Ramp eliteTraitChance = new Ramp(100, 0.25, 160, 0.75);
	public double traitLootMultiplier = 1.5;
	public double swiftSpeedBonus = 0.3;
	public int frostSlownessSeconds = 3;
	public float blazingFireSeconds = 4f;
	public int summonerHelpers = 2;

	// Explorer's Journal: draws the chunks within this radius (in chunks) around a player who carries one. Each chunk
	// drawn for the first time costs ink (fractions add up over chunks); redrawing is free. Refills: item id → ink per item.
	public int journalDrawRadius = 2;
	public double journalInkPerChunk = 0.5;
	public int journalMaxInk = 128;
	public int journalStartInk = 16;
	public Map<String, Integer> journalInkRefills = Map.of(
			"minecraft:coal", 4,
			"minecraft:charcoal", 4,
			"minecraft:ink_sac", 16,
			"minecraft:black_dye", 16,
			"minecraft:glow_ink_sac", 32);
	// Steady Hand perk: share of the ink cost taken away, by tier. Wide View: extra draw radius (chunks)
	public List<Double> steadyHandInkReductions = List.of(0.25, 0.5, 0.7);
	public int wideViewRadiusBonus = 1;
	public int journalMaxMarkersPerPlayer = 50;

	// Waypoints: elites drop shards (player kills only; the first elite a player kills always drops one).
	public Ramp eliteShardChance = new Ramp(0, 0.25, 100, 0.5);
	// Turning on a stone costs base + step × (stones you already own) shards; breaking it gives them back
	public int waypointShardCostBase = 1;
	public int waypointShardCostStep = 1;
	// Teleport cost in XP points (not levels): base + per 1000 blocks, capped. Distance is in Overworld blocks
	// (Nether ×8). Changing dimension adds the fee on top of the cap; trips to or from the End cost cap + fee.
	public int teleportXpBase = 15;
	public int teleportXpPer1000Blocks = 10;
	public int teleportXpCap = 50;
	public int teleportXpDimensionFee = 20;
	// Charge-up before the teleport; getting hurt or walking away cancels it
	public int teleportChargeTicks = 40;
	// Tamed pets that follow you (not sitting, not on a lead) within this range come along
	public double teleportPetRange = 16.0;
	// Pathfinder perk: share of the teleport cost taken away, by tier
	public List<Double> pathfinderCostReductions = List.of(0.25, 0.5);

	// Achievement tips: XP points (not levels) for the 1st, 2nd, 3rd tip of an achievement; further tips cost the last price
	public List<Integer> achievementTipCosts = List.of(10, 30, 75);

	public record FamiliarityTier(int kills, double damageModifier, String label) {
	}

	/** Armor material weights (e.g. "iron" for iron_helmet) at a rank. */
	public record GearWeights(int rank, Map<String, Double> weights) {
	}

	/** A value that grows linearly from fromRank to toRank and stays at "to" after it; 0 below fromRank. */
	public record Ramp(int fromRank, double from, int toRank, double to) {
		public double at(int rank) {
			if (rank < fromRank) {
				return 0;
			}
			if (toRank <= fromRank) {
				return to;
			}
			double t = Math.min(1, (rank - fromRank) / (double) (toRank - fromRank));
			return from + (to - from) * t;
		}
	}

	public record MobUnlock(String name, int rank, List<String> mobs) {
	}

	public record EliteMapDrop(String map, int rank, int weight) {
	}

	public record RichesDrop(String item, int tier, int weight, int min, int max) {
	}

	public static PamConfig get() {
		return instance;
	}

	public static void load() {
		instance = new PamConfig();
		if (Files.exists(PATH)) {
			try (Reader reader = Files.newBufferedReader(PATH)) {
				JsonElement json = JsonParser.parseReader(reader);
				if (json.isJsonObject()) {
					JsonObject overrides = json.getAsJsonObject();
					checkKeys(overrides);
					instance = GSON.fromJson(overrides, PamConfig.class);
				}
			} catch (IOException | RuntimeException e) {
				ProgressiveAdventure.LOGGER.error("Failed to read {}, using defaults", PATH, e);
			}
		} else {
			// Empty, so people find where overrides go; never filled in by the mod
			write(PATH, new JsonObject());
		}
		// Reference only, never read: rewritten every start so it always shows this version's defaults
		write(DEFAULTS_PATH, GSON.toJsonTree(new PamConfig()));
	}

	/** Logs which settings are overridden, and warns about keys that aren't settings (typos, removed options). */
	private static void checkKeys(JsonObject overrides) {
		Set<String> known = Arrays.stream(PamConfig.class.getFields())
				.filter(field -> !Modifier.isStatic(field.getModifiers()))
				.map(Field::getName)
				.collect(Collectors.toSet());
		for (String key : overrides.keySet()) {
			if (!known.contains(key)) {
				ProgressiveAdventure.LOGGER.warn("Unknown setting '{}' in {} is ignored (see {} for all settings)", key, PATH.getFileName(),
						DEFAULTS_PATH.getFileName());
			}
		}
		List<String> used = overrides.keySet().stream().filter(known::contains).toList();
		if (!used.isEmpty()) {
			ProgressiveAdventure.LOGGER.info("Config overrides: {}", String.join(", ", used));
		}
	}

	private static void write(Path path, JsonElement json) {
		try (Writer writer = Files.newBufferedWriter(path)) {
			GSON.toJson(json, writer);
		} catch (IOException e) {
			ProgressiveAdventure.LOGGER.error("Failed to write {}", path, e);
		}
	}

	public static double listValue(List<Double> values, int index) {
		return values.get(Math.clamp(index, 0, values.size() - 1));
	}
}
