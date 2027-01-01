# PAM: Progressive Adventure Mod — Design

> Living document: how the mod works and why, decisions, ideas and open questions.
> The pillars describe what is **built**; everything not built yet lives in [Ideas](#ideas).

**Status (2027-01-01):** 1.0.0 released (out of beta). All 7 pillars are built: hearts, metabolism,
Mining/Woodcutting/Digging/Farming/Melee/Archery/Fishing skills, bestiary, mob unlocks, elites + traits, 178 perks in 12
categories, the Adventure screen, waypoints and the Explorer's Journal. Much of it still needs a playtest: see the
[playtest checklist](#playtest-checklist).

## Vision

Vanilla Minecraft front-loads your power: you spawn with full health and hunger, and
the whole mob roster is out to get you on night one. The only progression is gear.

This mod makes the **player character and the world** progress together:

1. **Start weak, grow strong.** Fewer hearts and a hungrier body at the start. You earn
   upgrades through explicit, fun milestones.
2. **Get better by doing.** Repeating an action makes you better at it, with fast
   early gains that taper off.
3. **The world opens up as you grow.** Early nights only have a few basic mobs. New
   mob types, and rare stronger variants with better loot, appear as you progress.
4. **Exploring makes you stronger.** The best upgrades come from going somewhere new
   or trying something different, not from repeating the same thing.

### Principles (decided)

- **Fun first, also for kids.** No death penalty. Being strong at the end is the
  reward: a mob you've killed 100 times *should* feel easier than in vanilla.
- **The world never outgrows the player.** Difficulty follows your progress, but
  you should almost always feel stronger than what you face.
- **Explicit over invisible.** Upgrades come from named milestones with a toast and a
  checklist, not from silent stat creep.
- **Diminishing returns.** Big gains early, small gains later, so grinding isn't the
  best strategy.
- **Works on servers and LAN**, with players at different progress levels.
- **Configurable.** All numbers live in config.

### Non-goals (decided)

Things we deliberately leave out. Check here before building an idea that touches them.

- **Fighting farms or kill chambers.** No nerfs, no detection, no penalties. Progress needs the player
  to do the thing (land the hit, harvest the crop), so fully automatic farms give no progress, but
  anything where the player is involved counts fully. The goal is for a stronger player to need farms
  less, not for farms to stop working.
- **Mobs that scale with the player.** The world opens up with Rank (new mob types, rare elites), but
  normal mobs never get tougher to match you (see [Risks](#risks--things-to-watch), level-scaling treadmill).
- **A death penalty.** See Principles.
- **Several Minecraft versions at once.** One version at a time, no multi-version builds.
- **Server-only or client-only installs.** The mod is needed on both sides (synced progress, the
  Adventure screen, client-side perks).

---

## Core idea: one source, two rewards

```
ANY advancement (vanilla + PAM)
  ├──► +1/2/3 Adventure Rank (task/goal/challenge) ──► mob unlocks, elites
  │         └── every rank is also a perk point ──► spend on perks
  └──► some of them (milestones) also give hearts or a stomach upgrade
skill levels / mob types / rank ──► unlock which perks you may buy
```

- **Adventure Rank = perk points earned** (about 250 in total). Spending or resetting
  perks never changes it, so buying a perk never makes the world harder and a reset
  can't make it easier.
- **Milestones** are advancements with a heart/stomach reward: our own (Adventure tab)
  for things vanilla doesn't have, plus a list of vanilla advancements. No achievement
  exists twice, so only one toast pops.
- Hearts/stomach always grow automatically; perks are the choosable extras on top, so
  two players in the same world can grow differently. See pillar 6.
- One number (Rank) drives the world's difficulty, and every rank also gives a perk
  point, so the player gets stronger with every step the world takes.

### Milestones are vanilla advancements

Milestones are advancements: our own in the "Adventure" tab, or vanilla ones with a
reward added (their description is overridden in our lang file to show "Reward: ..."):

- The advancement screen, toasts and chat announcements come for free.
- Mostly data-driven (JSON), so adding a milestone is cheap.
- Rewards are never stored: hearts and stomach are derived from completed advancements, so they can't
  double-grant and balance changes reach existing players.
- Counts the vanilla triggers can't express (foods, crops, biomes, mob types, waypoints) are granted from
  code through a single `granted` impossible criterion.

---

## Feature pillars

### 1. Vitality: hearts from milestones

- Start with **5 hearts** (configurable). Cap around **15–20 hearts** in the late game.
- Each milestone grants **half a heart, a full heart or a stomach upgrade**. Big ones
  (bosses) grant more.
- A `max_health` attribute modifier (Bonus Heart perks add on top and ignore the cap).

#### Milestone list

What makes a good milestone:
- ✅ Makes you **go somewhere new** (biome, structure, dimension).
- ✅ Makes you **try a mechanic** you might skip (brewing, trading, taming, fishing).
- ✅ Clear and checkable: a kid knows when it's done.
- ❌ Pure grind ("break 10,000 stone", "walk 100 km").
- ❌ Luck-only or tedious (rare drops, full collections of everything).

Implemented: 30 PAM milestones + 20 vanilla advancements with a reward (half hearts unless noted):

| Category | Milestone (PAM tab)                        | Reward         |
|----------|--------------------------------------------|----------------|
| Survivor | Survive your first night                   | ½ heart        |
| Survivor | Wear a full set of iron armor              | ½ heart        |
| Gourmet  | Eat your first food / 3 / 8 / 15 foods     | stomach each   |
| Gourmet  | Eat 25 different foods                     | 1 heart        |
| Farmer   | Harvest 3 different crops                  | stomach        |
| Farmer   | Harvest 10 different crops                 | ½ heart        |
| Farmer   | Breed 5 different kinds of animals         | ½ heart        |
| Explorer | Visit 5 / 15 / 30 biomes                   | ½ / ½ / 1 heart|
| Explorer | Find a village                             | ½ heart        |
| Explorer | Turn on a Waypoint Stone                   | ½ heart        |
| Explorer | Travel between two Waypoint Stones         | stomach        |
| Explorer | Have 5 of your own Waypoint Stones on      | 1 heart        |
| Explorer | Ocean Monument / Ancient City / Woodland Mansion (reach it) | ½ heart each |
| Explorer | Draw 1000 chunks in your Explorer's Journal (Cartographer) | ½ heart |
| Hunter   | Defeat 5 / 15 / 30 different mob types     | ½ / ½ / 1 heart|
| Hunter   | Defeat the Elder Guardian / the Wither     | 2 hearts each  |
| Hunter   | Defeat an elite (Elite Slayer)             | ½ heart        |
| Crafter  | Get a diamond pickaxe                      | ½ heart        |
| Angler   | Fish up a treasure (Sunken Treasure)       | ½ heart        |
| Angler   | Catch all 4 kinds of fish (Fish Collector) | ½ heart        |

| Vanilla advancement                         | Reward   |
|---------------------------------------------|----------|
| Sweet Dreams, What a Deal!, Isn't It Iron Pick, Diamonds!, Not Today Thank You, Enchanter, Best Friends Forever, Fishy Business, Local Brewery, A Terrible Fortress, Those Were the Days, Eye Spy, Minecraft: Trial(s) Edition | ½ heart each |
| We Need to Go Deeper, The End?, Zombie Doctor, Hero of the Village, The City at the End of the Game | 1 heart each |
| Free the End                                | 2 hearts |
| A Balanced Diet                             | stomach  |

Totals: 30 hearts to earn (start 5, cap 20: 15 to earn, so there are many routes to
the cap) and 7 stomach upgrades (levels 0–7). 20 is our config cap, not a vanilla limit (vanilla
max_health goes to 1024); 20 hearts = two full rows on the HUD.

### 2. Metabolism: hunger annoying early, easy later

Keep the vanilla hunger bar size (20). Changing it is technically hard and breaks
regeneration rules and other mods. Instead, change **how hungry you get**:

- **Early game:** hunger drains faster (e.g. +50% exhaustion) and food gives less
  saturation. You have to think about food.
- **Stomach upgrades** (from Gourmet/Farmer milestones) step this down, ending
  *better* than vanilla: slower drain, more saturation, cheaper sprinting.
  The first two come fast (first food, 3 different foods) so progress is felt in
  the first session:

| Stomach level | Hunger drain | Food saturation | Reached by (typical)     |
|---------------|--------------|-----------------|--------------------------|
| 0             | ×1.5         | ×0.6            | start                    |
| 1             | ×1.35        | ×0.7            | first food               |
| 2             | ×1.2         | ×0.8            | 3 different foods        |
| 3             | ×1.0         | ×1.0 (vanilla)  | 8 different foods        |
| 4             | ×0.9         | ×1.1            | 15 different foods       |
| 5             | ×0.8         | ×1.2            | 3 different crops        |
| 6             | ×0.7         | ×1.3            | First Trip (waypoints)   |
| 7             | ×0.6         | ×1.4            | A Balanced Diet          |

- Stomach levels can come in any order; the table shows a typical one. The config lists need one entry per
  level (8 now); a missing entry reuses the last one, so a new stomach milestone needs a new entry too.
- A mixin on `FoodData` scales exhaustion and saturation. No HUD changes.

### 3. Proficiency: get better by doing

Use-based skills that level up with use. Gains follow a **diminishing curve**: the
first levels come quickly and feel great, later levels are slow and small.
Like the bestiary, skills **start below vanilla (−20% speed)**, reach vanilla around
level 4 (~64 blocks) and cap near +60%.

| Skill       | Trained by                       | Passive bonus                    |
|-------------|----------------------------------|----------------------------------|
| Mining      | Pickaxe blocks, rarer ores more  | Break speed                      |
| Woodcutting | Axe blocks                       | Break speed                      |
| Digging     | Shovel blocks                    | Break speed                      |
| Farming     | Harvesting grown crops, breeding | Extra harvest chance (see 3b)    |
| Melee       | Hand-to-hand hits on mobs, kills | Attack speed (see 3e)            |
| Archery     | Arrow/trident hits on mobs, kills | Bow/crossbow/trident draw speed (see 3c) |
| Fishing     | Catches (fish, junk, treasure)   | Bite speed (see 3d)              |

- Level = floor(√(xp / 4)); bonus curve and numbers are in the config.
- Mining XP by block: stone and others 1, natural deepslate 2 (takes twice as long to mine), obsidian and crying
  obsidian 10 (slow to mine), ores by rarity: coal, copper, nether quartz and nether gold 3, iron, redstone and lapis 5,
  gold 8, emerald 10, diamond 12, ancient debris 20, other mods' ores 3. So going deep for rare ores levels Mining faster than tunnelling near the surface.
- Farm blocks (crops, melons, pumpkins, cocoa, cane, cactus, bamboo) only train Farming, even
  though vanilla lets an axe mine some of them.
- The Character tab shows skills in two columns of 4 rows: 8 fit (7 used).
- No skill XP from blocks the player placed (stops place/break loops). Only logs, ores, obsidian and
  melon/pumpkin/cane/cactus/bamboo are remembered (max 10,000 per chunk, oldest forgotten); placed
  dirt, stone, sand, gravel, leaves and planks count like natural blocks.
- **Skills tab (advancements, rank only):** its own advancement tab. Per skill Journeyman at level 15 (task), Expert at
  30 (goal), Master at 50 (challenge); Jack of All Trades (every skill 10, goal) and All-Rounder (every skill 25,
  challenge). The all-skill levels are 10 and 25 so they never unlock together with a per-skill one. 47 rank in total,
  all late. Checked on every level-up and on join (levels from before these existed count).
- **Perks** at certain levels are the exciting part. Percentages alone feel flat. The level-up message names
  any perk that level just made available ("New perk: Replant"), unless another requirement is still missing.

### 3b. Farming skill

**XP sources:**

| Action | XP |
|---|---|
| Harvesting a fully grown crop (wheat, carrots, potatoes, beetroot, torchflower, nether wart, cocoa) | 1 |
| Harvesting melons and pumpkins (grown from stems, never player-placed) | 2 |
| Sugar cane, cactus, bamboo (only grown parts; the planted block is marked as placed) | 1 |
| Picking sweet berries (right-click) | 1 |
| Breeding animals (both players get XP if two players fed the parents) | 5 |

- No XP for planting or tilling (spammable), unripe crops, or automatic farms
  (only blocks a player breaks count). Bone meal grinding is accepted: it costs bones.
- **Passive bonus:** chance of +1 extra crop, 0% → ~50% with the usual diminishing curve.
- **No start penalty** (unlike Mining/bestiary): food is already harder early, a second
  penalty on food would be harsh for kids.

**Farming perks:**

| Perk | Effect | Requires | Cost |
|---|---|---|---|
| Light Step | You no longer trample farmland | — | 1 |
| Replant | Right-click a grown crop to harvest and replant it | Farming 5 | 2 |
| Sturdy Hoe I/II/III | 10/20/30% chance hoes use no durability | — / Farming 8 / 18 | 1/2/3 |
| Sturdy Hoe IV–VII | 50/70/80/90% chance | Farming 25 / 30 / 35 / 40 | 4/6/8/10 |
| Bountiful Harvest I/II | 10%/20% chance of double crop drops | Farming 10/25 | 2/3 |
| Harvester | Breaking or Replanting a grown crop with a hoe also does the grown crops in a 3×3 area | Farming 20 | 3 |
| Rancher | 15% chance of twins when breeding | Farming 3 | 2 |
| Green Thumb | 25% chance bone meal isn't used up | Farming 13 | 2 |

**Farmer milestones:** harvest 3 different crops (stomach), harvest 10 different crops
(½ heart), breed 5 different kinds of animals (½ heart).

### 3c. Archery skill

- **XP:** 3 per arrow a player shot that hits a mob, 5 for a kill with it (raised from 1/3: hits
  are much rarer than mined blocks; Archery 20 ≈ 320 kills, 40 ≈ 1300). Any mob counts (animals
  too), but not players, armor stands or blocked hits. Thrown tridents count like arrows (stabbing with one
  trains Melee).
- **Passive bonus:** bow, crossbow and trident draw speed, 0% → +50% with the usual curve. No start
  penalty: unknown mobs already take less damage early. The use timer itself runs faster, so the
  pull animation, zoom and crossbow charge match the real power.
- **No damage perks:** the bestiary is the damage progression (and already counts arrows).
  Damage perks would undercut it and need matching sword perks.

| Perk | Effect | Requires | Cost |
|---|---|---|---|
| Sturdy Bow I–VII | 10/20/30/50/70/80/90% chance bows and crossbows use no durability (tridents: Sturdy Weapon) | — / Archery 8 / 18 / 25 / 30 / 35 / 40 | 1/2/3/4/6/8/10 |
| Thrifty Quiver I/II/III | 10/20/30% chance a shot uses no arrow (like Infinity: that arrow can't be picked up) | Archery 3/8/18 | 1/2/3 |
| Fire Arrows | 15% chance the arrow is on fire | Archery 10 | 2 |
| Frost Arrows | 15% chance the arrow slows the mob it hits (Slowness II, 3s), snowflake trail. Mobs that can freeze (not undead, not burning) are also frozen at once for 2.5 s: one freeze hit of 1.5 damage (x5 for blazes, magma cubes, striders) | Archery 6 | 2 |
| Piercing Shot | Arrows fly through 1 extra mob (stacks with the Piercing enchantment) | Archery 15 | 2 |
| Steady Aim | Arrows turn up to 2°/tick toward the hostile mob nearest their path (15° cone, 20 blocks, in sight). Neutral mobs only when they target you; never animals, villagers, pets | Archery 20 | 3 |
| Ricochet | After hitting (or killing) a mob, a new arrow flies to the nearest other hostile mob within 8 blocks, with the same damage, fire and frost. Bounces once; can't be picked up | Archery 40 | 5 |
| Loyal Trident | Thrown tridents come back like Loyalty I (tridents that already have Loyalty keep theirs) | Archery 13 | 2 |

The arrow perks (Thrifty Quiver, Fire/Frost, Piercing Shot, Steady Aim, Ricochet) stay bows/crossbows only.

Poison arrows were dropped: zombies and skeletons are immune, so it would look broken to kids.

### 3d. Fishing skill

- **XP per catch:** fish 4, junk 2, treasure 10 (catches are slow: Fishing 10 ≈ 100 catches, 25 ≈ 600,
  35 ≈ 1,150, 50 ≈ 2,350). Treasure = vanilla's treasure loot: name tag, saddle, nautilus shell, enchanted book (item tag
  `progressive_adventure:fishing_treasure`) or an enchanted bow/rod, or a Sunken Riches find. Hooking mobs or items gives nothing.
- **Pace (computed, not timed; +1.5s per catch to reel in and cast):** vanilla no Lure ~21s per catch, Fishing 50 no
  Lure ~15s, vanilla Lure III ~8.5s, Fishing 50 + Lure III ~4.5s (the 1–4s swim-up is then the floor), + Sea's Favor
  ~3s. Rain is ~20% faster. Fishing 50 takes ~5 hours with Lure III, 10+ without.
- **Passive bonus:** bite speed, **+0% → +60%** with the usual curve. Starts at vanilla (no −20%): waiting is
  already the slow part. The wait before a fish swims up is divided by (1 + bonus), on top of Lure.
- AFK fish farms count (the player holds the rod), see Non-goals.

| Perk | Effect | Requires | Cost |
|---|---|---|---|
| Sturdy Rod I–VII | 10/20/30/50/70/80/90% chance fishing rods use no durability | — / Fishing 8 / 18 / 25 / 30 / 35 / 40 | 1/2/3/4/6/8/10 |
| Keen Eye | A bell rings when a fish bites; +1s (20 ticks) to reel in (vanilla 1–2s) | Fishing 3 | 1 |
| Lucky | +2 luck (vanilla attribute, like Luck of the Sea II): more treasure, less junk | Fishing 8 | 2 |
| Double Catch | 25% chance a fish catch gives the fish twice | Fishing 15 | 3 |
| Treasure Hunter | Treasure can be caught without open water (small ponds); also riches finds | Fishing 25 | 4 |
| Campfire Catch | Cod and salmon come out cooked | Fishing 5 | 1 |
| Sunken Riches I | 8% of catches in open water add a riches find: iron, emeralds, gold, Bottles o' Enchanting, glow ink | Fishing 10 | 2 |
| Sunken Riches II | Adds amethyst, Message in a Bottle (map), diamond, Waypoint Shard, music disc | Fishing 20, Riches I | 3 |
| Sunken Riches III | Adds Heart of the Sea, 4 trim templates (coast, tide, wild, wayfinder), enchanted golden apple | Fishing 35, Riches II | 4 |
| Sea's Favor | Riches chance 8% → 15%; fish swim up to the hook in half the time | Fishing 50, Riches I | 3 |

**Sunken Riches:** the list is `sunkenRiches` in config (item id, `#tag` for a random item of a tag, or `map`; tier,
weight, count). A find picks by weight among the entries of the tiers owned, so the common things stay common
and the best ones rare (Riches III: Heart of the Sea ~1.7% of finds). A find is an extra item next to the catch, gives
treasure xp (10), counts as treasure for Sunken Treasure, plays a chime and shows "Sunken riches: Diamond!". Same open-water
rule as treasure, so Treasure Hunter covers it too (AFK farms in small pools get none without it).
**Message in a Bottle** = a map picked like elite maps at the player's Rank (buried treasure from Rank 15, mansions
from 70); with no structure in range, one other entry gets a try.

Implementation: `FishingHookMixin` changes the wait, the swim-up (Sea's Favor) and the reel window (`Mth.nextInt` calls in
`catchingFish`), the caught items (`retrieve`, before the advancement trigger, so Double Catch fish and riches count),
`isOpenWaterFishing` (Treasure Hunter) and the dropped item stacks (`ItemEntity` in `retrieve`, after the trigger:
Campfire Catch, so Fish Collector still sees raw cod and salmon).

### 3e. Melee skill

One skill for every hand-to-hand weapon (sword, axe, mace, spear, trident stab), with perks grouped by weapon in
the Melee perk category. Built in four slices on 2026-10-26: a (skill, Wide Sweep, Hearty Kill), b (Whirlwind, Disarm, axe perks), c (shield
perks, in Defense), d (mace and spear).

- **XP:** 1 per hit on a mob that deals at least 2 damage (1 heart), 4 for a kill. The minimum stops spam-clicked
  weak hits (cooldown not filled) from counting. Sweeps, mace smashes and spear attacks count; thorns and
  explosions don't. Like Archery: any mob, not players, armor stands or blocked hits.
- **Passive bonus:** attack speed (how fast the attack cooldown fills), 0% → +30% with the usual curve, no start
  penalty. An `attack_speed` modifier that multiplies the total, so every weapon gets the same share faster
  (multiplying the base would add the same +1.2 attacks/s to a slow axe and a fast sword).
- **No damage bonus on your main hit:** the bestiary is the damage progression. Wide Sweep only changes the
  damage the *other* mobs take.
- **Sweeps hit like vanilla** (everything near the target that isn't on your team, also pets and villagers) unless
  you own **Careful Sweep**. The user wanted vanilla kept and the protection as a choice.

| Group | Perk | Effect | Requires | Cost |
|---|---|---|---|---|
| Any weapon | Quick Study | Kills count double towards familiarity | 5 mob types defeated | 2 |
| Any weapon | Sturdy Weapon I/II/III | 10/20/30% chance swords, spears, maces and tridents use no durability (axes: Sturdy Axe) | 5 / 15 / 25 mob types | 1/2/3 |
| Any weapon | Sturdy Weapon IV–VII | 50/70/80/90% chance | 25 / 30 / 35 / 40 mob types | 4/6/8/10 |
| Sword | Careful Sweep | Your sweep no longer hurts tamed pets, villagers or golems (not shulkers) | Melee 3 | 1 |
| Sword | Wide Sweep I/II | Sweep damage to the other mobs +25% / +50% of the hit (`sweeping_damage_ratio`, stacks with Sweeping Edge up to 1.0) | Melee 10 / 25 | 2/3 |
| Sword | Whirlwind | A sweep while sneaking hits every hostile mob within 3 blocks around you (not only next to the target), ring of sweep particles + wind sound. Same sweep damage, so it needs Wide Sweep I | Melee 18, Wide Sweep I | 3 |
| Sword | Disarm | 15% per sword hit: the mob's main-hand item drops next to it (skeletons then walk up and punch; zombies may pick it up again) | Melee 13 | 2 |
| Axe | Heavy Swing | Fully charged axe hit: extra knockback (1.0) and Slowness II for 2 s | Melee 8 | 2 |
| Axe | Sunder | Fully charged axe hit: the mob's armor −50% for 5 s (shield-break sound, crit sparks). The answer to elites in diamond gear | Melee 20 | 3 |
| Mace | Ground Pound | Holding a mace in the air (at least 2 blocks up), press sneak: dive straight down (1.5 blocks/tick). No fall damage on landing; hostile mobs within 3.5 blocks are pushed away like by vanilla's smash | Melee 15 | 3 |
| Mace | Shockwave I/II/III | A mace smash that hits a mob, and a Ground Pound landing, also hurt the hostile mobs within 3.5 blocks for 30/65/100% of a mace hit (attack damage + fall bonus, needs a fall of more than 1.5 blocks; e.g. 5 blocks: 22 → ~7/~14/22 damage) | Melee 30 / 40 / 50 + Rank 25 | 4/5/6 |
| Spear | Running Charge | On foot, the spear charge counts your speed ×1.75 (sprint ≈ 5.6 → 9.8 blocks/s): more charge damage, and riders get knocked off (iron spear: 11) | Melee 6 | 2 |
| Spear | Pinning Jab | Every hostile mob a jab hits gets Slowness II for 1.5 s | Melee 12 | 2 |

- "Fully charged" = cooldown over 90%, like vanilla's crit/sweep check. Vanilla resets the strength before the hit
  lands, so `PlayerMixin` stores it at the start of `Player.attack` (`PlayerAttackAccess`).
- Whirlwind wraps vanilla's sweep (`doSweepAttack`): another search box around the player and a hostile-only filter
  (Steady Aim's: hostile, or neutral and targeting you). Vanilla's 3-block distance check stays, so 3 is the radius.
- Sunder: a transient `armor` modifier (multiply total −0.5) that `Melee.tick` removes after 5 s. It lands with the
  hit, so it helps the *next* hits, not the one that cracked the armor. Disarm and the axe perks run on hits that
  give Melee XP (≥ 1 heart), also the ones from a sweep (so Whirlwind can disarm several mobs).
- Ground Pound is a client move (`AirMoves`, sneak pressed in the air, `GroundPoundPayload`); the server remembers
  the dive and handles the landing in `Player.causeFallDamage` instead of fall damage. The server also checks the
  2 blocks of air (else a modified client could cancel any fall). The dive is forgotten on the ground, on a ladder,
  in water, while gliding, once you stop moving down, or after 10 s. The dive keeps fall distance, so hitting a mob
  mid-dive is a big vanilla smash.
- Vanilla already does what the first ideas for these were: the mace smash pushes everything within 3.5 blocks
  (so Shockwave deals damage instead of pushing) and the spear jab already hits every mob along its reach (so
  Skewer became Pinning Jab). A sprint already passes the spear's damage and knockback speeds, so Running Charge
  mostly adds damage and the dismount.
- Running Charge scales the attacker's speed in `KineticWeapon.damageEntities` (first `dot`); Pinning Jab wraps
  `stabAttack` in `PiercingWeapon.attack`. Shockwave hits use player-attack damage (they count as Melee hits).

Hearty Kill (heal on a kill) is in Survival, since it works with any weapon.

**Shield perks** (Defense category, "Shield" heading; blocking is defense):

| Perk | Effect | Requires | Cost |
|---|---|---|---|
| Shield Bash | Attack click while blocking: pushes hostile mobs within 3 blocks in front of you away (once per second) | 5 mob types | 2 |
| Parry | A melee hit blocked within 0.5 s after the shield starts blocking goes back to the attacker (thorns damage credited to you, max 4 hearts) with knockback; "Parry!" + clang; 3 Melee XP | 10 mob types | 3 |
| Deflect | An arrow blocked in the same window flies straight back at its shooter (now your arrow) | 15 mob types, Parry | 2 |

- Window: vanilla's shield only blocks 5 ticks after raising; Parry counts the next 10 ticks (generous for ping).
  Holding the shield up doesn't parry: you raise it at the right moment.
- Explosions (direct entity = the creeper), piercing arrows (vanilla doesn't block them) and the Warden's sonic
  boom (bypasses shields) can't be parried. Parry uses thorns damage so it doesn't count as a Melee hit.
- Deflect marks the arrow when it's blocked; after vanilla bounces it (`AbstractArrow.onHitEntity` tail) it's aimed
  at the shooter, a little high for gravity, owned by the player.
- Shield Bash: vanilla drops attack clicks while an item is used, so the client checks at the start of its tick
  (before vanilla's key handling) and sends `ShieldBashPayload`; the server checks perk, blocking and cooldown.

### 4. Bestiary: mob familiarity

Each mob type you defeat builds familiarity, which changes how much damage you deal
to that type. **Unknown mobs are a bit tougher than in vanilla**, you break even
after a few kills, and then gains are big early and flatten out:

| Kills | Damage modifier | Label      |
|-------|-----------------|------------|
| 0     | −15%            | Unknown ("?" in the bestiary) |
| 1     | −10%            | Unfamiliar (mob appears in the bestiary) |
| 3     | −5%             | Unfamiliar |
| 5     | ±0% (vanilla)   | Known      |
| 15    | +5%             | Familiar   |
| 30    | +10%            | Familiar   |
| 60    | +15%            | Familiar   |
| 100   | +20%            | Expert     |
| 200   | +30%            | Master     |
| 500   | +35%            | Master (cap) |

- Example: a zombie (20 HP) vs. a wooden sword (4 damage) takes 5 hits in vanilla
  and 6 hits at −15%. Noticeable, not brutal.
- The label is visible (Bestiary tab, `/pam bestiary`, a toast on a new entry and an action-bar message
  on every new tier) so a penalty never feels like a bug: "I don't know this mob yet."
- An elite kill counts as 3 kills; the Quick Study perk doubles kills.
- **Assist kills:** everyone who hurt the mob during the fight gets the bestiary kill, not only the player
  who landed the last hit (vanilla's combat tracker already lists them, so no extra cost). Only the bestiary
  kill: loot, XP, Archery XP and the elite milestone stay with the killer. `assistKills` in config.
- The −15% stacks with the other early-game penalties (5 hearts, faster hunger).
  This is OK because early ranks only spawn zombies. Watch in playtests.
- At Master (200 kills) a zombie clearly goes down faster than in vanilla, but it takes several play sessions:
  zombies are almost the only early mob, so faster tiers (Master at 100, +50%) made the early game easy too soon.
- Only kills credited to a player count (the player or their arrow dealt the killing blow), so fully
  automatic farms give nothing. AFK farms where the player still lands the hit (kill chambers)
  count fully, on purpose (see [Non-goals](#non-goals-decided)).
- We keep our own kill counter (not vanilla `Stats.KILLED`) so old worlds don't get
  retroactive progress.

**What familiarity shows (mob page in the Bestiary tab):**

| Tier | Shows / gives |
|------|---------------|
| Unknown | "?" tile, where to find it, "Appears from Adventure Rank X" while it's still locked |
| Unfamiliar (1) | Name, 3D model (follows the mouse), kills, familiarity |
| Known (5) | Stats (health, attack in hearts, armor of a fresh mob) and a tip |
| Familiar (15) | Drops as item icons, hover says Often / Sometimes / Rarely |
| Expert (100) | Exact drop chances ("35% of kills") |
| Master (200) | Gold border, "Mastered" count, **50% chance of double loot** (`masterDoubleLootChance`) |

- Expert and Master are a lot of grinding, so their rewards stay small on purpose.
- Drops come from the server: it rolls the mob's loot table 1000 times as a player kill without Looting and
  sends the share of kills per item (cached per mob type until /reload). Sampling follows every loot condition
  the way the game does, so other mods' mobs work too. Equipment drops (elite gear) are not in it.
- Double loot = the normal loot table rolled once more, only for the killer, only with mob drops on and not
  for babies.
- Where-to-find hints and tips are hand-written lang text (`bestiary.progressive_adventure.where/tip.<ns>.<mob>`);
  mobs without one show "Nobody knows yet..." / no tips section (e.g. other mods' mobs).
- **Elite records:** for mobs that can be elites, the page shows elites defeated and which traits you've beaten
  (others "???"). Stored in `PlayerProgress` (`elite_kills`, `elite_traits`); counted for assists too.
- **Collections** (advancements, Rank only, no hearts: the user felt hearts are already plentiful):
  Night Watch (zombie, skeleton, spider, creeper; task), Deep Sea Hunter (drowned, guardian, zombie nautilus),
  Raid Breaker (pillager, vindicator, evoker, ravager, witch), Nether Hunter (zombified piglin, ghast, magma cube,
  blaze, wither skeleton, hoglin, piglin), End Hunter (enderman, endermite, shulker) as goals; Master Hunter
  (first Master) and Trait Collector (an elite with every trait) as challenges. Also checked on join, so old
  kills count.

### 5. World progression: mob unlocks and elite mobs

#### Mob unlocks by Rank (v0.3a)

Overworld hostile mobs unlock one group at a time as Adventure Rank (points earned,
~250 total, ~10 after about half an hour of focused play) goes up. Rank 20 is expected while still in the
Overworld (a few in-game days); everything is unlocked by Rank 50, so the world
reaches vanilla danger fairly quickly.

| Rank | New mobs                                         | Share of vanilla hostile spawns (roughly) |
|------|--------------------------------------------------|------------------------|
| 0    | Zombies (incl. husks, zombie villagers)          | ~⅙                     |
| 10   | Skeletons (incl. strays, bogged, parched)        | ~⅓                     |
| 15   | Raptors (only with Jurassic Cages)               |                        |
| 18   | Creepers                                         | ~½                     |
| 20   | Spiders (incl. cave spiders), drowned, frostbites | ~⅔                     |
| 30   | Endermen                                         |                        |
| 35   | T-Rex, Spinosaurus, Mosasaurus (only with Jurassic Cages) |               |
| 40   | Slimes (incl. sulfur cubes)                      |                        |
| 50   | Witches, pillager patrols                        | vanilla                |

- **Fewer mobs, not other mobs:** when vanilla picks a locked mob for a natural spawn,
  that spawn group is skipped. Night 1 has about vanilla's number of zombies and
  nothing else. Config `lockedMobReplacementChance` (default 0) can instead replace a
  locked mob with an unlocked one from the same biome, if nights feel too empty.
- **Only listed mobs:** normal animals are never touched. The spawn group doesn't matter: the dinosaurs of Jurassic
  Cages count as animals for spawning. In newly generated land the lowest rank of everyone online counts (nobody
  online = Rank 0); they can still appear there later through normal spawning.
- **Other mods:** groups of a mod that isn't installed are skipped and never shown.
- **Multiplayer:** the lowest rank among non-spectator players within 128 blocks of the
  spawn counts, so the world stays kid-friendly around a kid.
- **Visible:** chat message when a group unlocks ("New danger: Creepers can now
  appear!"), "Next: Creepers at Rank 18" on the Character tab (sent by the server, so
  it's correct even with a changed server config), and in `/pam`.
- **Untouched:** structure spawn lists (witch huts, outposts, monuments, fortresses),
  spawners, trial chambers, raids, spawn eggs, the Nether and End, phantoms, and mobs
  from other mods unless added to the config list.
- Groups, ranks and mob ids are all in the config (`mobUnlocks`), plus an on/off switch.
- **Creepers and health:** a point-blank creeper can kill even a vanilla 10-heart
  player without armor. By Rank 18 players usually have a few extra hearts and some
  armor, and Blast Guard exists. Watch in playtests.

#### Mobs get stronger: gear and elites (v0.3b)

Every natural Overworld hostile spawn uses the lowest Adventure Rank of nearby players (same rule as
mob unlocks), so the world stays kid-friendly around a kid playing near a parent.

**Normal mobs:** zombies and skeletons (and their variants) get a growing chance of 1–2
extra armor pieces, on top of vanilla's own: 0% at Rank 10 → 25% at Rank 100. Material
leather → chainmail (Rank 30) → iron (Rank 60). No stat changes; vanilla drop chances.

**Elites ("Elite Zombie"):**
- Mob types: zombies, husks, zombie villagers, drowned, skeletons, strays, bogged,
  parched, spiders, cave spiders, endermen, slimes. No creepers, witches or pillagers.
- Start 5 ranks after the type unlocks (zombies at Rank 5, skeletons 15, creepers never,
  spiders 25, ...): 2% of that type's spawns, +0.1% per rank, max 10%.
- 20% bigger (vanilla `scale` attribute), ×2 health at Rank 0 → ×3 at Rank 100, +25% damage, +0.5 knockback
  resistance (they barely get pushed back), named (name shows
  when you look at it). They despawn like normal mobs.
- Elite zombie types get a sword (stone / iron / diamond by rolled material).
- Zombie/skeleton types get gear that builds up gradually and randomly: every armor slot
  is rolled on its own (35% → 95% at Rank 160, at least 1 piece), and every piece and the
  weapon roll their own material. Odds per piece (blended smoothly between rows):

| Rank | Leather | Chain | Iron | Diamond |
|------|---------|-------|------|---------|
| 0    | 90%     | 10%   |      |         |
| 15   | 70%     | 30%   |      |         |
| 30   | 36%     | 55%   | 9%   |         |
| 60   | 18%     | 55%   | 27%  |         |
| 90   |         | 36%   | 55%  | 9%      |
| 120  |         | 9%    | 55%  | 36%     |
| 160+ |         |       | 10%  | 90%     |

  Result (simulated): Rank 18 avg 1.8 pieces, full set 3%; Rank 60 full set 11%; Rank 100
  full set 28%; Rank 160 full set 81%, full diamond 54%, often still 1–2 iron pieces.
  Enchant chance per item 10% (Rank 30) → 80% (Rank 150), level 5 → 30. Normal mobs roll
  materials like an elite at half their rank.

**Elite rewards** (scale with the rank the elite spawned at):
- Each armor piece and the weapon drop on their own roll, 20% each (`eliteGearDropChance`; vanilla rules: player
  kills only, random wear, Looting adds a little). Was 100%, which flooded chests with armor.
- XP ×3 → ×6 at Rank 100 (vanilla XP rules: player kills only).
- Bestiary: an elite kill counts as 3 kills.
- Bonus loot, player kills only: emerald 10% (1) → 50% (1–3) at Rank 100; enchanted book
  from Rank 40, 5% (level 5) → 25% (level 30); golden apple from Rank 80, 3% → 8%.
  Elites are only 2–10% of spawns, so this stays hard to farm, especially early.
- Treasure and explorer maps: one roll per elite, 5% at Rank 15 → 15% at Rank 100 (×1.5 for trait elites). Then a
  type by weight among those unlocked at the elite's rank: buried treasure (Rank 15, weight 4), trial chambers
  (Rank 30, 5), ocean monument (Rank 45, 5), woodland mansion (Rank 70, 2). No first-map guarantee. If no structure
  is within 50 chunks, one other type is tried, otherwise nothing drops. The map has vanilla's name, so you can see
  the type before opening it. The structure search runs on the server thread; `/pam elitemap <type>` shows its time.
- Waypoint Shards (see pillar 7).
- Milestone "Elite Slayer": defeat an elite, ½ heart. Everyone who hit it gets the milestone (needs `assistKills`).
  Bonus loot stays with the killer.
- Test command for ops: `/pam elite <mob>` spawns an elite at your rank.

**Traits (v0.3c):** from Rank 100, an elite has a 25% → 75% (Rank 160) chance of one
random trait, shown in its name instead of "Elite":

| Trait    | Effect |
|----------|--------|
| Swift    | +30% movement speed |
| Frost    | its hits and arrows give Slowness II for 3s |
| Blazing  | its hits and arrows set you on fire for 4s |
| Leaping  | leaps at you like a spider (not skeletons, slimes or spiders, which already leap) |
| Summoner | the first time a player hits it, calls 2 normal helpers of its kind |

Trait elites have ×1.5 bonus loot (and shard) chances. Test: `/pam elite <mob> [trait]`.

### 6. Perks: choosable upgrades

#### Perk points

- **Every advancement** with a visible entry gives perk points, vanilla and PAM:
  **task = 1, goal = 2, challenge = 3** (vanilla's own frame types, so hard
  advancements are worth more).
- Not counted: tab roots ("Minecraft", "Nether", ...) and recipe unlocks (they have
  no display).
- Points are **derived**, never stored: `available = earned − cost of owned perks`.
  Old worlds get points for advancements they already have, which is fine.
- Budget: vanilla advancements give ~175 points, PAM's 50 advancements (milestones, collections, structures, journal) add 81, so ~255 Rank in total (2026-11-09); the Skills tab adds 47 (late game), walking 9, the Challenges tab 45 and the other harder ones 19, so ~375. Buying all
  178 perks costs **627** (316 before the later Sturdy tiers, Sturdy Bow and Rod, and the auras), so owning everything is out of reach on purpose: those
  two are where leftover points go late in the game. Players can suggest perks and milestones through the GitHub
  issue forms.

#### Rules

- A perk has a **cost**, an optional **requirement** (skill level, mob types
  defeated or Adventure Rank) and an optional **prerequisite perk** (tier II needs I).
- Requirements are shown on locked perks so kids know what to do ("Reach Mining 15").
- **Free respec:** a "Reset perks" button refunds everything (no confirmation, it's free). No
  penalty, fits the family rule.
- Owned perks stay owned even if a config change lowers your points.
- Server validates every purchase (no cheating from a modified client).

#### Perk list

Skill perks built later have their tables in their own section: Farming in 3b, Archery in 3c, Fishing in 3d,
Melee (by weapon) and the Shield perks (Defense) in 3e.

| Category    | Perk                | Effect                                              | Requires            | Cost |
|-------------|---------------------|-----------------------------------------------------|---------------------|------|
| Mining      | Sturdy Pickaxe I    | 10% chance pickaxes use no durability               | —                   | 1    |
| Mining      | Sturdy Pickaxe II   | 20% chance (replaces I)                             | Mining 8, perk I    | 2    |
| Mining      | Sturdy Pickaxe III  | 30% chance                                          | Mining 18, perk II  | 3    |
| Mining      | Sturdy Pickaxe IV–VII | 50/70/80/90% chance                             | Mining 25 / 30 / 35 / 40, the tier before | 4/6/8/10 |
| Mining      | Prospector I        | 10% chance of double ore drops                      | Mining 10           | 2    |
| Mining      | Prospector II       | 20% chance                                          | Mining 25, perk I   | 3    |
| Mining      | Ore Sense           | Holding a pickaxe: particle trail points at the nearest ore within 12 blocks, coloured by ore type, bigger when closer | Mining 40 | 4 |
| Mining      | Treasure Sense      | Holding a pickaxe: white sparkle trail (every 2.5s) to the nearest diamond ore / ancient debris within 24 blocks; quiet amethyst chime once per block within 6 | Mining 50, Ore Sense | 5 |
| Mining      | Vein Miner          | Mining an ore also mines up to 16 connected ores of the same kind (sneak = off) | Mining 30 | 4 |
| Mining      | Cat's Eyes I/II     | 25% / 50% of Night Vision's brightening, always on  | Mining 5 / 35       | 2/3  |
| Woodcutting | Sturdy Axe I/II/III | Same as pickaxe, for axes                           | — / Woodcutting 8 / 18 | 1/2/3|
| Woodcutting | Sturdy Axe IV–VII   | 50/70/80/90% chance                               | Woodcutting 25 / 30 / 35 / 40 | 4/6/8/10 |
| Woodcutting | Lumberjack          | Chopping a log also chops up to 6 connected logs (sneak = off) | Woodcutting 10 | 2 |
| Woodcutting | Timber              | Chopping a log fells the whole tree (sneak = off)  | Woodcutting 25, Lumberjack | 4 |
| Woodcutting | Forester            | Lumberjack/Timber plant the matching sapling where the bottom log stood | Woodcutting 13, Lumberjack | 2 |
| Woodcutting | Clear Cut           | After Timber, the tree's leaves break at once (same drops as decay, Orchard applies) | Woodcutting 30, Timber | 2 |
| Woodcutting | Orchard             | Natural leaves you break: 5% apple, 0.04% golden apple (any tree) | Woodcutting 3 | 2 |
| Woodcutting | Bird's Nest         | 2% per natural log chopped with an axe: 1–2 of feather/egg/string/stick/seeds, 10% of nests also an emerald | Woodcutting 6 | 2 |
| Digging     | Sturdy Shovel I/II/III | Same, for shovels                                | — / Digging 8 / 18  | 1/2/3|
| Digging     | Sturdy Shovel IV–VII | 50/70/80/90% chance                              | Digging 25 / 30 / 35 / 40 | 4/6/8/10 |
| Digging     | Archaeologist       | 3% chance of a bonus find (flint, clay, bone, ...) from dirt, sand, gravel | Digging 10 | 2 |
| Digging     | Flint Finder        | 30% chance of an extra flint from natural gravel    | Digging 6           | 1    |
| Digging     | Path Maker          | Making a path with a shovel flattens a 3×3 square (sneak = single); each block uses durability | Digging 3 | 1 |
| Digging     | Relic Sense         | Holding a brush or shovel: trail to the nearest suspicious sand/gravel within 16 blocks | Digging 15 | 2 |
| Digging     | Excavator           | Shovels dig a 3×3 square facing you (sneak = off)   | Digging 20          | 4    |
| Melee       | Sturdy Weapon I/II/III | 10/20/30% chance swords, spears, maces, tridents use no durability | — / 10 / 20 mob types defeated | 1/2/3 |
| Melee       | Sturdy Weapon IV–VII | 50/70/80/90% chance                              | 25 / 30 / 35 / 40 mob types | 4/6/8/10 |
| Melee       | Quick Study         | Kills count double towards familiarity              | 5 mob types defeated | 2   |
| Defense     | Sturdy Armor I/II/III | 10/20/30% chance armor and shields use no durability| 5 / 10 / 15 mob types defeated | 1/2/3 |
| Defense     | Sturdy Armor IV–VII | 50/70/80/90% chance                               | 20 / 25 / 30 / 35 mob types | 4/6/8/10 |
| Defense     | Blast Guard I/II    | 15% / 30% less damage from explosions               | 5 / 10 mob types    | 2/3  |
| Defense     | Arrow Guard I/II    | 15% / 30% less damage from projectiles              | 5 / 10 mob types    | 2/3  |
| Defense     | Fire Guard I/II     | 15% / 30% less damage from fire, lava, burning      | 5 / 10 mob types    | 2/3  |
| Defense     | Tough Hide I/II     | 10% / 20% less damage from mob hits (melee)         | 5 / 10 mob types    | 2/3  |
| Defense     | Steady Stance       | 30% knockback resistance                            | 10 mob types        | 2    |
| Health      | Bonus Heart I/II/III| +1 heart each, on top of milestone hearts (ignores cap) | Rank 5 / 10 / 20 | 3/4/5|
| Health      | Iron Stomach        | Immune to the Hunger effect (rotten flesh, husks)   | —                   | 1    |
| Survival    | Long Arms           | +1.5 blocks block reach                             | Rank 10             | 2    |
| Survival    | Deep Breath I/II/III | ~30s / ~45s / ~60s of air underwater (vanilla 15s) | — / Rank 10 / Rank 25 | 1/2/3 |
| Survival    | Diver               | Mine underwater at full speed (Aqua Affinity)       | Rank 10             | 2    |
| Health      | Second Wind         | Dropping below 3 hearts gives Regeneration II for 5s (2 min cooldown) | — | 2 |
| Health      | Steady Healing I/II | Natural healing costs 25% / 50% less hunger (stacks with the stomach) | — / Rank 10 | 2/3 |
| Health      | Quick Healing I/II  | Healing without saturation: half a heart every 3s / 2s (vanilla 4s). Same hunger per heart; starving stays at 4s | Rank 5 / 15 | 2/3 |
| Health      | Deep Reserves       | Healing without saturation works down to 4 food icons (vanilla 9), so you eat less often and 2 cooked meals fill you up | Rank 10 | 3 |
| Health      | Hearty Kill I/II/III | Defeating a hostile mob (any weapon) heals ½ / 1 / 1½ hearts, at most once per second | 10 / 20 / 30 mob types | 2/3/4 |
| Survival    | Keepsake I/II/III   | On death you keep: your armor / also hotbar and offhand / everything, also XP. Curse of Vanishing still destroys items | — / Rank 5 / Rank 10 | 1/2/3 |
| Survival    | Way Back            | After a death, a red trail (only you see it) points to the spot for 5 minutes, or until you are within 4 blocks. Chat gives the coordinates. Buying it within 5 minutes of a death starts the trail for the time left | — | 1 |
| Survival    | Faithful Friend     | A tamed pet (wolf, cat, parrot...) that would die gets 2 hearts, Regeneration II and Resistance IV for 10s, teleports to you and sits down. Needs you online in the same dimension. `/kill` still kills. Not horses | — | 1 |
| Movement    | Fleet Foot I/II/III | +5% / +10% / +15% movement speed                    | Rank 10 / 25 / 40   | 2/3/4|
| Movement    | Soft Landing        | Fall 3 more blocks before taking damage             | —                   | 2    |
| Movement    | Spring Step         | Jump strength +0.08 (~1.7 blocks, over fences)      | Rank 5              | 2    |
| Movement    | Step Up             | Step height 1.0: walk up full blocks                | Rank 5              | 2    |
| Movement    | Sure Feet           | Soul sand and honey don't slow you down             | —                   | 1    |
| Movement    | Sneaky Feet         | Sneaking speed 0.3 → 0.5                            | —                   | 1    |
| Movement    | Shadow Step I       | Sneaking: mobs notice you at half their normal distance | Rank 10         | 2    |
| Movement    | Shadow Step II      | Sneak > 8 blocks from a chasing mob: it gives up and can't see you (while sneaking) for 10s, unless you hit it | Rank 25, perk I | 3 |
| Movement    | Mantle              | Jump against a wall up to 2 blocks high while walking forward: pull yourself up | Rank 15 | 3 |
| Movement    | Double Jump         | One extra jump in the air (not while wearing an elytra) | Rank 30         | 4    |
| Exploration | Pathfinder I/II     | Waypoint trips cost 25% / 50% less XP               | Rank 15 / 35        | 2/3  |
| Exploration | Steady Hand I/II/III | Explorer's Journal uses 25% / 50% / 70% less ink   | 100 / 500 / 1500 chunks drawn | 1/2/3 |
| Exploration | Wide View           | Journal draws 3 chunks around you instead of 2      | 300 chunks drawn    | 2    |
| Exploration | Treasure Marks      | Treasure/explorer maps in your inventory show their target on the journal | Rank 15 | 2 |
| Movement    | Swimmer I/II        | Water movement efficiency 0.33 / 0.66 (Depth Strider) | Rank 5 / 20       | 2/3  |
| Movement    | Tailwind I/II/III (aura) | Everyone nearby moves 4% / 7% / 10% faster     | Rank 40 / 80 / 120  | 5/8/12 |
| Defense     | Guardian I/II/III (aura) | Everyone nearby takes 5% / 10% / 15% less damage from mobs (hits, arrows, explosions), on top of the other Defense perks | 20 / 30 / 40 mob types | 5/8/12 |
| Health      | Warm Hearth I/II/III (aura) | Everyone nearby heals half a heart every 10 / 7 / 5 s once nothing hurt them for 8 s, without hunger cost | Rank 40 / 80 / 120 | 5/8/12 |

**Auras** work on the player who owns them, on all players and on tamed pets (anyone's) within 16 blocks, but not on
another scoreboard team. So they are useful alone and better together. You can have all of them on at once; the price keeps
that rare. Auras of one kind don't add up: the strongest counts.

Implementation notes:
- Durability: one hook where items lose durability; chance by tool type. Runs after Unbreaking, so they multiply: Unbreaking
  III with Sturdy VII makes a tool last about 40 times as long (accepted: an endgame reward).
- Auras: one status effect per aura (amplifier = tier - 1), renewed every second while in range, gone about 4 s after. Gives the
  icon, the syncing and "strongest counts" for free. Shown like a beacon's effect, without particles.
- Prospector: re-drops the block's loot (respects Fortune). Skipped when the drop is
  the ore block itself (Silk Touch).
- Timber / Lumberjack: breaks connected logs (max 64 / 6), each log uses durability and gives skill xp.
- Vein Miner / Excavator work like Timber: extra blocks go through `destroyBlock`, so each one uses
  durability, gives skill xp and can trigger Prospector/Archaeologist; player-placed ores and logs
  are skipped (Excavator digs placed dirt/sand too, since those aren't remembered). Vein Miner counts deepslate and normal variants of an ore as one vein (conventional ore
  tags). Excavator: the 3×3 plane follows the look direction (flat when looking more than 45° up
  or down), only shovel blocks without a block entity (so never suspicious sand/gravel).
- Sense perks (`BlockSense`, client): one scanner that skips chunk sections whose palette can't
  contain the target, so a 24-block radius for rare blocks stays cheap.
- Perks that change extra blocks (Timber, Lumberjack, Vein Miner, Excavator, Harvester, Replant, Path Maker)
  skip blocks the player couldn't change by hand: spawn protection and Adventure mode, the same checks as a
  normal break. Replant doesn't fire a break event, so claim mods only stop it if they block right-clicks.
- Clear Cut: 10 ticks after felling (leaf distance spreads one block per tick), breaks the
  non-persistent leaves at decay distance 7 in the felled logs' box + 7. Only leaves that would
  decay anyway, so a neighbouring tree is never touched. Breaks 32 leaves per tick (no lag spike
  or particle burst from a huge canopy).
- Forester: only when the broken log is the bottom one (no log below) and the sapling can survive
  there. Single saplings for 2×2 trees (dark oak, big spruce/jungle) won't grow into the big tree.
- Cat's Eyes: client mixin on the lightmap, raises the night-vision intensity it already uses.
- Player-placed logs are never felled, so houses are safe.
- Defense guards: multiply incoming damage before armor (stacks with Protection
  enchantments). Only the first matching type counts: explosion, projectile, fire, then
  hits whose direct source is a mob. Uses vanilla damage type tags, so modded damage works.
- Deep Breath / Soft Landing / Fleet Foot / Bonus Hearts and the other attribute perks (Spring
  Step, Step Up, Sure Feet, Sneaky Feet, Swimmer, Diver, Long Arms, Steady Stance): vanilla attributes.
- Shadow Step: mixin on `LivingEntity.getVisibilityPercent` (what mobs use to notice targets,
  vanilla sneaking already gives 0.8). II clears the target of mobs chasing a sneaking player from
  further than 8 blocks (checked every 10 ticks, action-bar message) and makes the player invisible
  to that mob (visibility 0 = noticed only within 2 blocks) for 10s while sneaking. Hitting it
  re-aggros (revenge targeting ignores visibility).
- Double Jump / Mantle: movement is client-driven, so the client (`AirMoves`) moves the player and
  sends a payload; the server checks the perk, allows one of each per time in the air, resets fall
  distance and plays a sound (and cloud particles for Double Jump). Double jump = a normal jump
  (`jumpFromGround`, so Spring Step adds to it) but without the sprint push (decided 2026-10-26: it sent players
  flying forward). Mantle: falling or near the top of a jump, pushing
  forward into a wall whose top is 0.6–1.9 blocks above the feet, with room to stand on it; never
  on fences/walls (collision taller than 1 block).
- No 3×3 mining for pickaxes (trivialises caving and building); Vein Miner instead.

---

### 7. Waypoints: travel between places you found (v0.4a)

Elites drop **Waypoint Shards**; shards turn on **Waypoint Stones**; you travel between stones
for XP. Rewards fighting elites and exploring far away, and leaves a visible network of
places you've been.

- **Shards:** from elites, player kills only (and rarely as a Sunken Riches II find, see 3d). Chance 25% → 50% at Rank 100 (×1.5 for
  trait elites). The **first elite a player kills always drops one** (checked via the Elite
  Slayer milestone, no extra data). A helper who gets the milestone that way also gets their one
  guaranteed shard, straight into their inventory. Random shard drops stay one roll per elite.
- **Waypoint Stone:** crafted from 8 stone bricks around a compass. Right-click with enough
  shards in your inventory → name screen → it turns on (glows, soft particles, floating name).
  Your Nth stone costs N shards (`waypointShardCostBase` + `Step` × stones you own). Breaking
  it gives the shards back, so moving a stone is never a punishment. Owner sneak + right-click
  (empty hand) renames it.
- **Shared:** every player sees and can use every stone; each pays their own XP.
- **Tough:** blast-proof, pistons can't move it, only the owner or an op can break a
  turned-on stone.
- **Travel:** right-click a stone → list of all other stones with cost, owner and distance.
  Only from stone to stone.
  2-second charge-up with particles; getting hurt or walking away cancels it (nothing paid).
- **Cost in XP points, not levels**, so it doesn't feel harsh at level 30 vs level 3
  (30 points ≈ 2 levels at level 3, ¼ level at level 30): 15 + 10 per 1000 blocks, max 50.
  Distance is in Overworld blocks (Nether ×8), so a trip costs the same in every dimension.
  Changing dimension adds +20 on top of the cap; to/from the End always costs 50 + 20.
- **Arrival:** next to the stone, facing it, on solid ground, not in lava or with your head
  underwater; on top of it as a last resort. No room → refused, nothing paid. A stone that
  disappeared is removed from the list.
- **Pets** (tamed, following: not sitting, not on a lead) within 16 blocks come along. You get
  off mounts and boats; they stay behind.
- **Milestones:** Waypoint (first stone, ½ heart), First Trip (first teleport, stomach),
  Network (5 of your own stones turned on, 1 heart).
- **Perk:** Pathfinder I/II (Exploration, Rank 15/35, 2/3 points): trips cost 25% / 50% less.
- **Ops:** `/pam waypoint list`, `/pam waypoint tp <name>` (free, no charge-up),
  `/pam waypoint remove <name>` (turns the stone off, drops its shards there). Creative players
  pay no shards or XP.
- Storage: one shared list on the Overworld (Fabric world attachment). The floating name is a
  text display entity; orphaned ones are removed when they load.

### 8. Explorer's Journal: a map you draw by walking

Helps kids learn to find their way: the map only shows where someone has been, north is always up, and drawing costs
ink, so exploring has a small price and squids get an extra use. (The idea came from the Antique Atlas mod; the name
is ours.)

- **Item:** crafted from a book, an empty map and an ink sac (shapeless); starts with `journalStartInk` (16) ink.
  Stacks to 1. Losing it (death, dropped, in a chest) loses only the item: **the map is not stored in the item**, a new
  journal shows it all again.
- **One map per server**, shared by everyone: an Overworld attachment (`JOURNAL_MAP`), per chunk 16×16 vanilla packed
  map colours. Everyone who carries a journal draws into it and every journal shows all of it.
- **Drawing:** every second, for each player in the Overworld who carries a journal (anywhere in the inventory),
  the loaded chunks within `journalDrawRadius` (2) are drawn, nearest first. A chunk drawn for the first time costs
  `journalInkPerChunk` (0.5; was 1 in 0.8.0, halved because ink ran out too fast) ink from the **first** journal in the inventory; chunks someone else drew are free.
  Redrawing is free: the chunk you stand in every second, plus one other chunk in reach per second, so builds show
  up. Colours and shading follow vanilla's map at 1 pixel per block. Creative players pay no ink.
- **Ink:** shown as a blue bar on the item (red when empty) and "Ink: 37 / 128" in the tooltip. Refill by clicking
  an item onto the journal in your inventory, like a bundle: coal or charcoal +4, ink sac or black dye +16, glow ink
  sac +32 (`journalInkRefills`), up to `journalMaxInk` (128). Left-click adds as many as fit, right-click one; ink is
  never wasted (an item that doesn't fit completely stays). Out of ink: one action-bar message until it draws again.
- **In your hand:** like a vanilla map (both hands when the other one is empty), 128×128 blocks around you, with the
  markers in that area. In the End only the paper shows.
- **Journal screen** (right-click): the map on vanilla's map paper, north up, N/E/S/W on the edges, ink and a hint
  line below. Scroll to zoom (½, 1, 2 or 4 screen pixels per block; it remembers the zoom), drag to move, "Back to
  me" follows you again. The game doesn't pause and the map updates while open. In the End it says the journal can't
  draw there.
- **Nether map** (2026-11-29): the journal shows the map of the world you're in; the Nether has its own shared map and
  markers (attachments on the Nether world), same ink price. A top-down view would only show the bedrock roof, so it's
  **flat, the same for everyone and not read at your height** (that would confuse): per block the **biome** (most
  common of 5 heights, Y 32–96, since Nether biomes change with height), **lava** (looking down through the roof and
  the first open space under it; lava source blocks there = a lava sea or lake; lava falls don't count), drawn 55%
  see-through orange over the biome, and **structures** (real piece shapes: fortress bridges and corridors, bastions,
  ruined portals; modded ones as "Old building"), filled with an outline (bastions in gold). Structures show as soon as
  their land is drawn, even unseen: on purpose, it makes fortresses (blaze rods) much easier to find. Darker pixels
  where biomes meet. Hovering the map names what's there (vanilla biome names, "Nether Fortress", "Lava"). Pixels are
  one byte in the mod's own format (`NetherMap`: biome, structure, lava bits), painted with the mod's colours on the
  client, so lava can be see-through. Nether chunks are drawn once, never redrawn. Respawn anchor shows like the bed.
- **You:** with a **compass in your inventory** you're vanilla's player arrow pointing where you look, otherwise
  vanilla's white dot. A small reason to carry one more item.
- **Markers** (shared, like the map): right-click a drawn spot → name (max 24 letters) and one of 9 icons (vanilla's
  X and 8 banner colours). Names show under markers at zoom 1 and closer. Right-click your own marker to remove it
  (ops can remove any). At most `journalMaxMarkersPerPlayer` (50) per player. Only on drawn land. Also shown, with
  vanilla map icons: Waypoint Stones (blue, with their name), your bed or respawn point (red, only yours), where you
  last died (red triangle, only yours, from vanilla's last death location). Hover a marker for its name, owner and
  "120 blocks north-east" (distance and direction from you, to practise reading directions).
- **Network:** the client asks for the area it shows (in hand: around you; screen: the visible area, up to 96×96
  chunks) every second and right away when it changes; the server only sends chunks that changed since it last sent
  them to that player, in packets of at most 512 chunks, and the markers only when they changed. Only with a journal in
  your inventory; any part of the shared map may be looked at.
- **Perks** (Exploration, "Explorer's Journal" heading; Pathfinder is under "Waypoints"): Steady Hand I/II/III (ink
  costs 25% / 50% / 70% less; needs 100 / 500 / 1500 chunks drawn; 1/2/3 points); Wide View (draws 3 chunks around you
  instead of 2; 300 chunks drawn; 2 points); Treasure Marks (treasure and explorer maps in your inventory show their
  target on the journal; Rank 15, when elites start dropping maps; 2 points). "Chunks drawn" = chunks you drew first
  (paid for), stored per player (`PlayerProgress.chunksDrawn`), so these perks are earned by doing. Steady Hand pays
  whole ink and keeps the rest as credit, so ¾ ink per chunk is exactly 3 ink for 4 chunks.
- **Advancements** (Explorer): Dear Diary (make a journal, task), Mapmaker (100 chunks drawn, task), Cartographer (1000
  chunks drawn, goal, ½ heart), X Marks the Spot (first marker, task). Only Cartographer has a reward, like the hard
  structure finds.

### 8b. Walking and Challenges (advancements, rank only)

- **Walking** (Explorer, Adventure tab): distance on foot from vanilla statistics (walk, sprint, crouch, swim, on and under
  water; no horse, boat, elytra, climbing or falling), checked every second, so distance from before counts. A stuck kid can
  always earn rank by going on a trip: Stroll 5 km (normal), Hiker 25 km (normal), Far Walker 50 km (goal), Long Road
  100 km (goal), World Walker 250 km (challenge). 9 rank.
- **Challenges tab** (its own advancement tab, `challenge/Challenges`): doing something well, not often. 45 rank. Nothing
  counts in creative or spectator. Progress is in memory per player (gone on logout or restart), except creepers defused,
  attacks parried and deflected kills, which are statistics (vanilla's statistics screen).
  - **Untouchable** (challenge): 10 kills of monsters (`Enemy`) in the Overworld in one night (dark = when beds work)
    before you get hurt that night.
  - **Nailed the Landing** (goal): from the highest point since you last stood, swam, climbed, rode or flew (elytra too),
    land at least 30 blocks lower on the ground or in water, unhurt. Slow falling spoils it; a drop of more than 5 blocks in
    one tick counts as a teleport and starts over.
  - **Defused** (goal): 5 creepers defeated while swelling (hissing), over any time.
  - **Sharpshooter** (goal): 10 arrow (or thrown trident) hits on mobs in a row; an arrow of yours that hits a block without
    hitting a mob first resets it. Ricochet's extra arrows don't count as misses.
  - **Comeback** (goal): defeat a monster with 1 heart (2 health) or less.
  - **Ghost** (challenge): 400 of the about 545 seconds of a night in the Overworld with sky light 8+ at your feet (outside),
    awake, not on peaceful; and from dark to morning no damage and no hit on anything.
  - **Brave** (challenge): the killing blow on an elite with nothing in the four armor slots (a shield is fine).
  - **Not a Scratch** (challenge): from your first hit on an Ender Dragon or Wither until it dies, no damage taken.
  - **Safe and Sound** (challenge): you're a hero of a won raid and no villager died within 96 blocks of it (vanilla's
    raid search). A restart during a raid forgets deaths so far.
  - **Perfect Parry** (goal): 25 melee attacks parried with the Parry perk, over any time (statistic `Attacks Parried`).
  - **Right Back at You** (goal): a mob killed by its own arrow after Deflect sent it back (the shooter is remembered,
    Deflect makes the player the arrow's owner). **Payback** (goal): 10 kills with deflected arrows, over any time
    (statistic `Deflected Kills`). **Arrow Wall** (challenge, harder than Payback: the timing must be right every time):
    5 deflects in a row; an arrow that hurts you resets it.
  - **Bare Knuckles** (goal): the killing blow on a zombie (any `Zombie`, so husks and drowned too) with an empty hand. Not
    on your very first monster ever (checked just before the death, before vanilla's triggers), so it never comes with
    vanilla's Monster Hunter.
  - **Two for One** (goal): 2 monsters killed by sword hits in the same tick (one swing and its sweep). Sword only, so it
    can't come from the same mace smash as Shockwave Combo. Sweep damage is small without Sweeping Edge or Wide Sweep.
  - **Quick Hands** (goal): 5 monster kills within 10 seconds.
  - **Shockwave Combo** (challenge): one mace smash or Ground Pound shockwave hurts 3+ monsters (the one hit counts; needs
    the Shockwave perk).
  - **Trick Shot** (goal): a phantom, blaze or ghast killed by an arrow. **Skewered** (goal): one arrow hits 3 mobs
    (Piercing Shot or a Piercing crossbow).
  - **Tree:** one branch per kind, each a chain from easy to hard: movement (Nailed the Landing → Ghost), melee (Bare
    Knuckles → Two for One → Quick Hands → Shockwave Combo), danger (Defused → Comeback → Untouchable → Brave → Not a
    Scratch), archery (Trick Shot → Sharpshooter → Skewered), shield (Perfect Parry → Right Back at You → Payback → Arrow
    Wall), village (Safe and Sound). More challenges join a branch.
  - Known overlaps with the never-two-at-once rule: a first raid, dragon or Wither won perfectly also gives the vanilla
    or PAM advancement for it at the same moment (accepted for now: different achievements, not one counting the other).
- **Other harder advancements** (Adventure tab, rank only): **Spelunker** (goal, after Traveler: lush caves, dripstone caves
  and the deep dark in your visited biomes, so earlier visits count), **Shopping Trip** (normal, after Neighbors: trade
  with villagers of 5 jobs, stored as `traded_professions`), **Master Trader** (goal, after it: trade with a Master-level
  villager), **Max Power** (goal, after Shiny!: Sharpness V or Protection IV on an item in your inventory, JSON only),
  **World Atlas** (challenge, after Cartographer: 5,000 chunks drawn), **Grand Network** (goal, after Network: 10 stones),
  **Long Jump** (goal, after First Trip: a waypoint trip over 3,000 blocks; not on the very first trip, so it never comes
  with First Trip), **Elite Hunter** (challenge, after Elite Slayer: elites of 8 mob types; "every type" can't work, cave
  spiders only come from spawners and those never become elites). 19 rank.

### Advancement order (K screen)

Advancements that share a parent are listed by `Achievements.SIBLING_ORDER`: earlier ones first, related ones together
(Adventure tab by category: Survivor, Gourmet, Farmer, Explorer, Hunter, Crafter, Angler; Skills in Character tab
order). Streaks are chains of parents, so they stay together (the list is depth first). Anything not listed (vanilla,
other mods) goes normal, goal, challenge, then by id. A new advancement with siblings needs a place in that list.

## UI

Keep it simple and close to vanilla.

- **Milestones:** our own "Adventure" tab in the vanilla advancement screen.
- **Adventure screen:** one window opened with **K** (rebindable in Controls), using
  vanilla's tab bar so it looks like the world-creation screen. Clicking a tab button, also the current
  tab's, starts that tab fresh (detail page, scroll, filter, perk category). Closing and reopening keeps
  everything as it was. Four tabs:

#### Character tab
- **Progress:** Adventure Rank, the next mob unlock ("Next: Creepers at Rank 18"), available perk
  points, hearts (as heart icons) and stomach level. Details (what Rank is, hunger drain %) are in
  hover tooltips. The stomach tooltip also shows the foods you ate as an icon grid (sorted by name) and how many new ones until the next
  Gourmet milestone, never the foods still missing.
- **Skills:** two columns of 4 rows (room for 8). Each skill: tool icon, name and level, xp bar to
  the next level and the bonus as a number ("+35%", red below vanilla). Hover for the details: the
  bonus in words, how much xp to the next level and the next perk the skill unlocks.

#### Perks tab
```
┌──────────────────────────────────────────────────────┐
│ Perk points: 7                       [Reset perks]   │
│ ┌──┐┌──┐  Mining                                     │
│ │⛏•││🪓│  ┌────────────────────────────────────────┐ │
│ └──┘└──┘  │ ⛏ Sturdy Pickaxe III             3 pts │ │
│ ┌──┐┌──┐  │   ■■□□□□□                                │ │
│ │🥄││🌾•│  │ 💎 Prospector I                  2 pts │ │
│ └──┘└──┘  │   □□                                     │ │
│  ... 12 icon tiles, 2 per row ...                 │ │
│           └────────────────────────────────────────┘ │
└──────────────────────────────────────────────────────┘
```
- **One row per perk:** the tiers of a perk share a row, which shows the next tier to buy (the last one with ✔ when all are
  owned) and a pip per tier. The tooltip lists what you have now and all tiers with their price. Rows never move, also not
  after a reset. Clicks on a row are ignored for half a second after buying, so a double click doesn't buy two tiers.
- Tooltips wrap at 200px (`AdventureScreen.wrappedTooltip`): long perk descriptions ran off the screen.
- Categories are icon tiles of 20px, 2 per row (room for 16). Hover a tile for its name; the selected category's
  name is the heading above the list. A small gold dot on a tile means a perk there can be bought now.
- Perks can have a **group** (Melee: one per weapon); the list then shows a small gold heading above each group,
  so a long category reads as a few short lists.
- Category tiles on the left, perks of the selected category on the right (scrolls when a
  category has more perks than fit). Hover a perk for its full description.
- States: owned (✔), buyable (cost in gold, click the row), too expensive (cost in red),
  locked (🔒). What blocks a locked perk is only in the row tooltip: one hover per row,
  no separate hover on the lock icon.
- Reset perks has no confirmation (it's free); the button tooltip says so.

#### Bestiary tab
- Grid of spawn-egg icons for every mob with a spawn egg, hostile mobs first, with
  pages. "Discovered 12 / 84" (and "Mastered N") at the top.
- Undiscovered mobs show a dark "?" tile ("Defeat one to discover").
- Hover: name, kills, familiarity label, damage modifier. Click opens the mob's page (also for undiscovered
  mobs, to see where to find them).
- Mob page: Back and </> buttons; left a model box (big "?" when undiscovered: GUI entity rendering forces full
  brightness, so no black silhouette) with kills, familiarity, next tier and the Master bonus; right the
  sections Where to find, Stats, Tips, Drops, Elites. Locked sections say "Locked: reach Known (5 kills)".
- Tile border colour by tier (dark grey for Unknown/Unfamiliar → light grey Known → green Familiar →
  aqua Expert → gold Master).

#### Messages
- Chat: hearts gained, stomach upgrade, perk points / Rank gained, mob unlocks, waypoint actions.
- Action bar: skill level-up, new familiarity tier, Shadow Step II escape, Bird's Nest.
- Toast: new bestiary entry (advancement-style, with the spawn egg).
- `/pam` and `/pam bestiary` are text fallbacks for the screen.

---

#### Achievements tab
- **Grid:** every advancement with a display except the tab roots (they give no Rank), one block each, under headings per
  tab with a count (Milestones first, then vanilla's tabs, other mods' last). Scrollable; a button switches between All and
  Not done. Vanilla's advancement screen stays as it is. Secret advancements show "?" until done, and have no tips to buy.
- **Tip of the day:** a "Free tip" button left of the filter shows it on hover (a box above the grid took too much room). Free, the first tip of a random achievement that isn't done and whose parent is done, not saying which
  achievement it belongs to. Changes once per in-game day; no "new tip" button, or you could click through them all for free.
- **Page:** description, Rank it gives, tips, then progress for achievements with several parts ("31 / 40") and the names of
  what's missing. Monsters Hunted only shows a count, so new mobs stay a surprise.
- **Tips:** practical how-to text, 1 or more per achievement by how hard it is, written from the vanilla data files.
  Bought in order with XP points (config `achievementTipCosts`, 10/30/75; later tips cost the last price), per player, kept for good.
  All free to read once the achievement is done. Lang keys `achievement.progressive_adventure.tip.<namespace>.<path with dots>.<n>`;
  the client counts which exist, so adding a tip needs no code, and an achievement without tips says "Nobody knows yet...".
- The client only receives advancements near ones the player did, so the tab asks the server for the full list each time it opens.

## Ideas

**The one place for everything not built yet.** When an idea comes up, add it here (with a date when
it's new); when it gets built, move its description into the pillars above and log the decision.
Players can suggest more through the GitHub issue forms.

### New skills
- **Auto-smelt (2026-10-26):** a Mining perk that smelts ores (Campfire Catch for fish was built 2026-11-09).
- **Lava Fishing (2026-11-09):** a late Fishing perk to fish in lava in the Nether (magma cream, quartz, gold nuggets,
  blaze rods, rarely netherite scrap). The hook has to survive lava and wait for bites there: the most work, so later.

### Milestones and Rank
- **Rank 30 gap (2026-11-09 playtest):** Rank 30 comes at a good pace in the Overworld, then progress
  stalls. The structure achievements and the journal advancements (both 2026-11-09) fill it; the user is happy with
  them. Watch in longer play whether more is needed.
- **Harder advancements (2026-11-09, picked by the user; rank only, no hearts).** Rank 30 is easy, so these are goals and
  challenges that come later or need skill, never more early tasks. Two advancements must never unlock at the same moment
  (see decisions log). All built (Skills tab in 3, the rest in 8b) except:
  - **More challenges** for the Challenges tab as they come up.
  - **Rejected:** all structure advancements (each structure already has one), stand high and deep, Home Sweet Home (for
    now), cake/suspicious stew, every fishing treasure (luck), highest stomach level (self-referencing: it would unlock
    together with the last stomach milestone), bestiary Expert on 10 / Master on 5 / 25 elites (the first-discovery
    counts and Master Hunter already cover it).
- More milestones: raise a shield, buried treasure. Check first that vanilla
  has no advancement for it (if it does, put the reward on the vanilla one).
- **Playing together (2026-10-31, still being explored):** a Mentor bonus (a lower-level player earns more skill XP near a higher-level
  one, so kids can catch up; could be an aura, **Good Teacher**) and a few milestones that need two players, e.g. a waypoint trip together. Co-op perks too
  (Guardian, Feed a Friend). Limits from the user: a solo player must not see things they can't unlock, and playing alone
  must not feel underpowered. Open proposal: co-op content stays hidden until you first play near someone.
- **Group goals or random quests (2026-10-31, rejected for now):** a Family project ("100 wheat") needs a quest system
  we don't have, and random quests without a story feel boring and useless.

### Food and hunger
- **Well Fed (diet variety):** eating a varied diet gives a temporary buff (slower hunger drain, small regen).
  Rewards only (2026-10-31): the earlier "same food gives less" part felt like a penalty on top of the early hunger.
  Teaches kids to farm several crops, fits the Gourmet milestones.
- Show the stomach level as a small icon next to the hunger bar.

### Perks
- **More auras (2027-01-01, after playtesting the first three):** Work Song (break blocks 5/10/15% faster, Mining), Battle Cry
  (5/10/15% more damage, Melee), Shared Feast (hunger drains 10/20/30% slower, Farming), Good Teacher (see Playing together).
  Same price, 5/8/12.
- **Snowball Fighter (2026-12-30):** a perk that makes thrown ice balls and snowballs hit harder or freeze longer. First play with ice
  balls: are they fun enough to use? Also look at the announced throwing disc once it is in Minecraft.
- A trail home (to bed/spawn), like the Sense perks.
- Wall Slide.
- Auto-smelt.
- Fireproof Skin (overlaps Fire Guard, so maybe not).
- Animal Friend: can't be an attribute (tempt range belongs to the animal), needs a mixin.

### Bestiary
- **Look-at info (2026-10-26, on hold):** a small "Zombie ❤ 14/20" line under the crosshair for Known mobs,
  instead of floating health bars (rejected: changes vanilla too much). The user wants the HUD vanilla for now.
- **More bestiary content (2026-10-26):** the user feels there's still a gap after the mob pages; more ideas
  welcome (e.g. per-mob behaviour notes, biome/dimension filters, a "favourite"/tracked mob).
- First-discovery XP burst: dropped for now (collections already add Rank); the toast is built.

### Mobs and elites
- **More elite weapons (2026-10-25):** elite zombies always get a sword; they could also roll an axe (and maybe
  other weapons) by material. A mob hitting with an axe disables your shield for a few seconds (vanilla), which
  can surprise kids, so axes maybe only from a higher rank. Maces are probably too strong.
- **Recycle elite gear (2026-10-25):** elites drop a lot of armor and weapons. Vanilla smelts iron, chainmail and
  gold gear into a single nugget each, which feels poor for a whole piece; diamond and leather gear can't be
  recycled at all. Idea: a grindstone/recycling station that returns part of the ingots or diamonds (more for less
  worn gear), or salvaging into something useful.
- Mob unlocks / elites in the Nether and End (vanilla spawns there for now). Elites alone would be enough
  (2026-10-31): today those dimensions add no new elites or shards, and leaving their mobs unlocked is less work.
- **An earlier elite trait (2026-10-31):** traits start at Rank 100 of ~250, so until then elites only differ by
  gear. One mild trait around Rank 40–50, like Swift, would add variety much sooner.
- **Wanted elites (2026-10-31, the user likes it, not now):** a named target ("Wanted: Grimbone the Elite Skeleton")
  with a map to where it was last seen. More boss-like than normal elites: a lot of health, so it's worth teaming
  up (the user's addition). Reuses elites, traits and maps. Rewards shards, XP and loot but no Rank, so Rank still
  comes only from advancements. Could grow into the hunting requests parked for a quests feature.

### Waypoints
- Teleport from anywhere (not only stone to stone), e.g. as a Pathfinder III tier.

### Building
- **Comfortable home (2026-10-31, the user likes motivating building):** nothing rewards building yet. When you
  sleep, the mod counts nearby comfort blocks (lanterns, bookshelves, flowers, a jukebox) and gives a "Well Rested"
  buff for the next day, like Valheim's comfort system. Scans only when you sleep, so it stays cheap. Could also
  have a "Home Sweet Home" milestone.

### Exploration
- **Explorer's Journal, later (2026-11-09):** caves, drawn as a slice at your height and stored per height
  band (how Xaero's and JourneyMap do it), e.g. as a perk or with glow ink. Overworld structures on the map once someone
  has seen them (left out of slice 2: needs "seen" detection; the Nether map shows them right away). Nether portals on
  the map with where they lead in the other world (1 Nether block = 8 Overworld blocks); looking at the other world's
  map from where you are; a cheaper Nether ink price (less to explore there). Other players on the map (not asked for; think about privacy on
  public servers). Revisit losing the journal on death (the user wants to look at it again later).
- **Journal in hand gets in the way (2026-11-09 playtest, left as is):** looking down shows the map, like a vanilla map.
  Options if it bothers: only show it in the off-hand, or a smaller map in one hand. Already works (vanilla): with
  something in the other hand (e.g. a shield) the map is smaller and held in one hand; the user likes that.
- **Heart containers in loot:** rare items in structure chests (dungeons, temples, ancient cities) that grant a
  bonus heart.
- **Biome bonuses:** first visit to a biome grants a small one-time XP bonus to a related skill.
- **Shrines/landmarks:** small custom structures with a challenge and a reward.

### UI
- Pin one achievement as your current goal, with what's left on the HUD (the mod Just Show Me Criteria does this).
- Search box in the Achievements tab (the mod Advancements Search exists because people want this).
- Hints that appear on their own while playing, e.g. near a relevant block (the mod Hintful Advancements teaches through jokes in extra advancements). Doubtful: buying a tip is a choice on purpose.
- Toasts instead of chat/action-bar messages for level-ups and Rank-ups (new bestiary entries have one).

---

## Risks & things to watch

1. **Level-scaling treadmill.** If mobs get stronger exactly as fast as the player,
   progress feels pointless (Oblivion's famous problem). Mitigated by elites being
   rare and every Rank-up also granting hearts.
2. **Early frustration.** 5 hearts + faster hunger + no death penalty should be
   fine, but needs playtesting with the kids.
3. **Mod compatibility.** Spawn restrictions may clash with mods that add mobs.
4. **Scope.** Many small systems. Build in thin vertical slices.

---

## Decisions log

- 2026-10-24: Target servers + LAN, not just singleplayer.
- 2026-10-24: No death penalty (family-friendly).
- 2026-10-24: Bonuses use diminishing returns. Late-game player is stronger than vanilla.
- 2026-10-24: Hearts come from explicit milestones (custom advancements).
- 2026-10-24: Keep the hunger bar size. Progress via metabolism (drain/saturation).
- 2026-10-24: Adventure Rank gates mob unlocks and elite chance (Rank redefined later the same day, see below).
- 2026-10-24: Elites are rare, recognisable and drop their gear.
- 2026-10-24: Structure mobs always spawn. Nether/End keep vanilla spawns for now
  (changing them is a later idea).
- 2026-10-24: Mod ID `progressive_adventure`.
- 2026-10-24: UI: milestones in the advancement screen; skills + bestiary in one
  tabbed screen.
- 2026-10-24: Target Minecraft 26.2 on Fabric.
- 2026-10-24: Name: "PAM: Progressive Adventure Mod" (Pam's HarvestCraft clash
  accepted; it hasn't been updated in years).
- 2026-10-24: Unknown mobs take less damage (−15%) until you've killed a few.
- 2026-10-24: Tool skills start at −20% break speed (after first playtest: levelling felt rewarding).
- 2026-10-24: Two tracks: hearts/stomach stay automatic (milestones); every
  advancement gives perk points for choosable perks. Skills gate perks. Free respec.
- 2026-10-24: v0.2 = perks + Adventure screen (character, perks, bestiary); mob
  unlocking moves to v0.3.
- 2026-10-24: v0.2 playtested: GUI, perks and perk reset work. Character tab got a
  separate Progress section + tooltips because rank looked skill-based.
- 2026-10-24: Farming skill (v0.2.x): XP from grown crops + breeding (no separate
  Ranching skill), extra-harvest bonus, no start penalty, Replant is a perk.
- 2026-10-24: Ore Sense perk: client-side particle trail toward nearest ore (12 blocks),
  only with a pickaxe in hand. Requirement Mining 40 (was briefly removed for testing, restored 2026-10-25).
- 2026-10-24: Deep Breath split into 3 tiers. (Replant/Harvester requirements were briefly removed for
  testing, restored 2026-10-25.)
- 2026-10-24: Defense perks are specific (explosion, projectile, fire, mob hits), no general
  damage reduction: a general one would make the others pointless, and Bonus Hearts already
  act as general protection. Gated on mob types defeated (5 / 10), kept easy.
- 2026-10-24: Fleet Foot split into 3 tiers (+5% each; ranks later rescaled to 10/25/40, see below).
- 2026-10-24: Mob unlock order: zombies → skeletons → creepers → spiders →
  endermen → slimes → witches. Elites per mob type (later set to 5 ranks after the type unlocks).
- 2026-10-24: **One progression model.** Adventure Rank = perk points earned from all
  advancements (not perks owned: buying shouldn't make the world harder, reset shouldn't
  make it easier). Rewards can sit on vanilla advancements; the 8 PAM milestones that
  duplicated vanilla (bed, trade, iron pickaxe, enchant, brew, Nether, End, dragon) were
  removed, so no double toasts. 10 more vanilla advancements got rewards. Rank-gated perks
  rescaled (Bonus Heart 5/20/40, Deep Breath 10/25, Fleet Foot 10/25/40). The name stays
  "Rank" (not "level": clashes with XP and skill levels).
- 2026-10-24: Mob unlocks (v0.3a): Rank 5 skeletons, 12 creepers, 20 spiders + drowned,
  30 endermen, 40 slimes, 50 witches + patrols. Locked mobs are skipped (fewer hostile
  mobs early, animals untouched), replacement chance configurable. Elites after a playtest.
- 2026-10-24: Elites (v0.3b): normal mobs slowly wear more gear; rare elites (2→10%) are
  bigger/tougher/named with gear that improves with Rank. Gear, XP (×3→×6) and bonus loot
  (emeralds, books from 40, golden apples from 80) scale with Rank, player kills only, so
  it's hard to farm early. Traits only at very high Rank, later (v0.3c).
- 2026-10-24: Elite traits (v0.3c): Swift, Frost, Blazing, Leaping, Summoner, from Rank 100
  (25% → 75%), ×1.5 bonus loot. Exploration-helper drops stay parked.
- 2026-10-24: Elite gear is rolled per piece (count, material, enchant) with odds that shift
  slowly with Rank, instead of fixed full sets per tier (full chainmail at Rank 18 felt too much).
- 2026-10-24: UI declutter: perk rows show only an icon (✔ / 🔒) or the cost, details
  and blockers live in the single row tooltip. Next-perk line removed from skills, rank
  and stomach details moved to tooltips, perk reset without confirmation.
- 2026-10-25: Farm blocks never train tool skills (an axe on a pumpkin gave Woodcutting XP).
  Ore Sense, Replant and Harvester playtested; their requirements are restored.
- 2026-10-25: Archery skill with draw speed as its passive bonus (not a perk). Perks: Thrifty
  Quiver, Fire/Frost Arrows, Piercing Shot, Steady Aim, Ricochet (Archery 40, 5 points). Poison
  dropped for now, no damage perks (bestiary covers damage).
- 2026-10-25: New perk categories **Movement** (Fleet Foot and Soft Landing moved there) and
  **Swimming** (Deep Breath moved there) so Survival stays short; perk ids unchanged, so owned perks
  stay owned. New: Spring Step, Step Up, Sure Feet, Sneaky Feet, Shadow Step I/II, Mantle, Double
  Jump, Swimmer I/II, Diver, Long Arms (Survival), Steady Stance (Defense). No double jump with an
  elytra equipped (jump in the air starts gliding). Category rows are 19px so 10 fit.
- 2026-10-25: Spring Step clearing fences (and animal pens) is fine.
- 2026-10-25: Orchard golden apple chance 0.2% → 0.04% per leaf: with Timber + Clear Cut a tree
  breaks ~60-100 leaves at once, so 0.2% gave a golden apple every 5-8 trees (now ~1 in 30).
- 2026-10-25: Second perk round: Sturdy Weapon III; Treasure Sense (Ore Sense II: diamonds +
  ancient debris, 24 blocks, chime once per block so it never nags), Vein Miner (no 3×3 for
  pickaxes), Cat's Eyes I/II (partial night vision; light around you would need lighting hacks or
  light blocks that stop mob spawns). Woodcutting: Lumberjack (6 logs) becomes Timber's prerequisite,
  Timber moves to Woodcutting 25 / 4 points; Orchard (leaves) and Bird's Nest (logs) trigger on
  different blocks so they don't compete. Digging: Excavator, Path Maker, Relic Sense (vanilla
  suspicious sand/gravel). Then also Clear Cut, Forester and Flint Finder.
- 2026-10-25: **Waypoints (v0.4a):** shards only from elites (first elite always drops one);
  stones are shared; the Nth stone you own costs N shards, refunded on break; travel only
  stone to stone, cost in XP *points* (fair at any level) by distance, capped (cap to revisit
  after playtest); Nether included, distance in Overworld blocks, +20 for a dimension jump;
  pets come along, mounts don't; particles + floating name; milestones Waypoint / First Trip /
  Network; Pathfinder perk lowers the cost; op commands list/tp/remove.
- 2026-10-25: **Placed blocks (performance):** only remember blocks where place/break farming
  matters (logs, ores, melon/pumpkin/cane/cactus/bamboo); placing dirt/gravel/leaves again is more
  hassle than it's worth (vanilla gravel flint isn't protected either). Max 10,000 per chunk, then
  the oldest is forgotten. One mutable set per chunk instead of copying it on every place/break.
- 2026-10-25: **Progress sync once per tick (performance):** every progress change used to send the
  whole record to the client. Now changes are collected and sent once at the end of the tick (also
  before a save or respawn, so nothing is lost on logout). The server still decides all XP, so this
  changes nothing for cheating.
- 2026-10-25: **Clear Cut spread over ticks (performance):** 32 leaves per tick. Timber and Vein
  Miner stay instant: spreading them would feel slower and needs handling for tool switches,
  walking away and logging out, and their caps (64/16) keep them cheap enough.
- 2026-10-25: **Mob unlock rank table (performance):** required ranks per mob type are looked up
  in a table built at server start instead of comparing id strings on every spawn attempt. Small
  gain (estimated <1% of a tick before), done because it's cheap.
- 2026-10-25: **License: MIT** (was All-Rights-Reserved), ahead of a first Modrinth release, so
  people can fork and send PRs.
- 2026-10-25: **First public release = 0.4.0, Alpha channel** on Modrinth. Icon: the Waypoint Shard
  on a night sky (more memorable than a heart). Feedback goes through GitHub issue forms (bug,
  playtest feedback, perk/feature idea).
- 2026-10-25: **Releases are automated:** a `/release` Claude skill prepares version + changelog
  and pushes a tag; a GitHub Action uploads to Modrinth and makes a GitHub release. Only the
  latest Minecraft version is supported (no multi-version builds for now).
- 2026-10-25: **Audit** ([AUDIT.md](AUDIT.md)): First Trip was a 7th stomach upgrade but the tables stopped at
  level 6, so an 8th level was added (×0.6 drain, ×1.4 saturation). Perk budget kept: all perks cost 206 of ~217
  Rank, so owning everything is an endgame goal; more advancements may come later, and players can suggest perks
  and milestones as GitHub issues. The `v0.2.0` tag question is dropped (0.4.0 is the first release).
- 2026-10-25: **Config holds only overrides.** The mod used to write every setting back to the config file, which
  froze the defaults of the first launch, so rebalances never reached existing players (also singleplayer/LAN).
  Now the file only has what someone changed; `progressive_adventure.defaults.json` lists all settings as a
  reference. Done before the first release, so no migration (old files deleted). The mob unlock radius is no
  longer a setting: it's fixed at 128 = vanilla's spawn distance (smaller let far spawns skip the lock).
  Known limitations for players/admins live in README.
- 2026-10-25: **0.4.0 released** (tag `v0.4.0`, Alpha) on Modrinth and as a GitHub release, with much of the
  playtest checklist still open. From now on players have real saves and configs: removing or renaming a perk,
  milestone or setting needs a migration or a CHANGELOG note.
- 2026-10-25: **DESIGN.md cleanup:** all not-built ideas moved into one [Ideas](#ideas) section; the pillars only
  describe what's built. Checked against the code; stale bits fixed (Perks tab mockup with 10 categories, bestiary
  tier colours, which messages use the action bar, perk "later ideas" that were already built).
- 2026-10-26: **Bestiary upgrade.** Mob pages (grid + click → page with 3D model) instead of only a tooltip.
  Tiers unlock info: Known = stats + tip, Familiar = drops, Expert = exact drop chances, Master = 50% double loot.
  Rewards for Expert/Master stay small because reaching 60/100 kills is a grind. Where-to-find hints for every
  vanilla mob, shown even before discovery. Collections are advancements with Rank only (no hearts), plus Master
  Hunter and Trait Collector. Elite records per mob. Assist kills (cheap: vanilla's combat tracker). New entry =
  toast; no XP burst (collections already give Rank). **No health bar / HUD change** for now: the user wants the
  HUD vanilla (look-at info line stays an idea). Hunting requests belong to a future quests feature.
  Drop chances are sampled on the server (1000 loot rolls) rather than read from the loot table structure.
- 2026-10-26: **Slower, smaller familiarity bonuses.** 100 zombie kills came fast (zombies are almost the only
  early mob) and +50% made you strong too soon. Now +5/+10/+15% at 15/30/60 (Familiar), +20% Expert at 100,
  +30% Master at 200, +35% at 500 (was +10/+20 Familiar, +35 Expert 60, +50 Master 100, +55 at 250). Elites
  stay at 3 kills (they're ≤10% of spawns, so barely matter) and Quick Study stays at double. Master's 50%
  double loot stays. No playtest item: feedback from players later.
- 2026-10-26: **Non-goals section** added under Vision. No protection against farms or kill chambers: the
  mod should make them less needed by making the player stronger, not stop them working. Fully automatic
  farms still give no progress (the player has to do the thing). The idea "kill chambers count for less" is
  dropped. Also listed there: mobs scaling with the player, a death penalty, multi-version builds,
  server-only or client-only installs (all decided earlier).
- 2026-10-26: **Swimming perk category removed** to make room for Fishing: Deep Breath and Diver moved to
  Survival, Swimmer to Movement. Rule: one category per skill plus Defense, Survival and Movement (10 with
  Fishing). Perk ids unchanged, so owned perks stay owned.
- 2026-10-26: **Character tab in two columns** (room for 8 skills; 7 planned with Fishing and Combat). Rows show
  level, bar and bonus number only; "x / total" xp moved to a hover tooltip with the bonus in words, xp to the
  next level and the next perk the skill unlocks.
- 2026-10-26: **Fishing skill** built (see 3d): trained by catches, passive bonus = faster bites starting at vanilla
  (+0%, not −20% like the other skills; waiting is already the slow part). Perks: Lucky, Keen Eye, Double
  Catch, Treasure Hunter. Campfire Catch (cooked fish) left out for now, with auto-smelt for Mining as a
  matching idea. XP raised to fish 4 / junk 2 / treasure 10 since catches are slow (1 xp each would need
  ~400 catches for level 10). Treasure Hunter at Fishing 25. Milestones Sunken Treasure (code-driven) and Fish
  Collector (vanilla `fishing_rod_hooked` criteria, all four fish), ½ heart each, new Angler category.
- 2026-10-26: **Melee skill** (slice a built, see 3e): one skill for all hand-to-hand weapons, not one per weapon
  (one Character tab row, XP isn't split when you switch weapons; same as Archery covering bows and crossbows).
  Passive bonus attack speed, +0% → +30%. Perks change how you fight, never the main hit (bestiary = damage).
  The Combat perk category becomes **Melee** (category ids aren't saved, perk ids unchanged) with weapon group
  headings in the list instead of an 11th category; shield perks will go to Defense; Second Wind moved to Survival
  with the new **Hearty Kill I/II/III** (½ / 1 / 1½ hearts per hostile kill, 1 s cooldown so a sweep through a crowd
  heals once). Sword: **Wide Sweep I/II** (more sweep damage, the vanilla way) *and* Whirlwind later (more moves are
  fun). Sweeps never hit pets, villagers or golems (always on). **Tridents:** thrown ones train Archery and get the
  draw speed bonus; Loyal Trident perk in Archery. Owning every perk is out of reach for now (97 perks cost 232 of
  ~220 Rank); more milestones later. Sweep protection first shipped always on; the user wanted vanilla kept, so it
  became the **Careful Sweep** perk (Melee 5, 1 point) the same day. Slices: a = skill + Wide Sweep + Hearty Kill + headings, b = Whirlwind, Disarm,
  axe perks, c = Parry/Deflect/Shield Bash, d = mace and spear moves.
- 2026-10-26: **Melee slice b:** Whirlwind needs Wide Sweep I (without it the sweep does 1 damage and Whirlwind
  would feel broken) and wraps vanilla's sweep instead of being its own attack. Sunder is a 5 s armor crack
  (−50%) instead of "ignore armor on this hit": simpler, visible, and it rewards following up. Disarm drops the
  item (no special loot rule), so it can also free a drowned's trident.
- 2026-10-26: **Shield perks (Melee slice c)** in Defense under a "Shield" heading, gated on mob types like the
  other Defense perks. Parry window 10 ticks after the shield starts blocking; reflected damage capped at 4 hearts
  and dealt as thorns (credited to the player, no Melee hit XP; a parry gives its own 3 XP). Shield Bash is a
  client-detected attack click while blocking (vanilla ignores those), 1 s cooldown, pushes only (no damage).
- 2026-10-26: **Melee slice d (mace, spear):** vanilla already pushes mobs on a mace smash and the spear jab already
  hits every mob in its line, so Shockwave deals damage (30% of the fall bonus, hostile mobs only) and Skewer was
  replaced by Pinning Jab (slow). Ground Pound is a client air move like Double Jump, landing handled on the server
  instead of fall damage. Running Charge ×1.75 on-foot speed. Melee now has 15 perks in 5 groups; all perks cost 261.
- 2026-10-26: **Combat review** ([AUDIT.md](AUDIT.md), Melee skill review): Ground Pound checked on the server too,
  dives forgotten when the fall ends without a landing; shared `Targets` and `Cooldown` helpers. **Sturdy Weapon**
  (was "Sturdy Blade", swords only) now covers swords, spears, maces and tridents; axes keep Sturdy Axe so nothing
  gets two Sturdy perks. Bestiary goes back to the grid when you leave a world. AUDIT.md now has a **Minecraft
  update checklist** of hooks that could silently break on an update.
- 2026-10-26: Perk group headings stay as they are (only Melee and the Shield perks use them; they don't add much
  to the other categories). Tooltips in the Adventure screen wrap, since long perk descriptions went off screen.
  Avoiding all fall damage (Double Jump, Ground Pound) and the double jump's sprint push are open questions.
- 2026-10-26: **Double Jump has no sprint push.** It called vanilla's jump, which adds +0.2 blocks/tick forward when
  sprinting; with little drag in the air that second push was a big dash. Now it only adds height (Spring Step and
  Jump Boost still count).
- 2026-10-26: **0.5.0 released** (tag `v0.5.0`, Alpha): Melee (slices a–d + shield perks), Fishing, trident Archery,
  bestiary pages/collections, two-column Character tab. Released before most of it was playtested (user's call).
- 2026-10-31: **Skill perks spread over the levels.** At Rank 10 with no skill levels almost nothing reflected how you
  play. Sturdy I (tools and weapon) has no requirement, Sturdy II/III and Thrifty Quiver II/III are level 8/18, Sturdy
  Weapon II/III 10/20 mob types. Small perks moved to levels 3/5/6/8/12/13, strong ones stayed put, none got harder.
  Aim for 10–12 useful choices at Rank 10.
- 2026-10-31: **Shockwave II/III** (Melee 40 / 50 + Rank 25, cost 5/6): 30/65/100% of a full mace hit, so tier III can
  one-shot zombies from about 5 blocks late in the game (user: fine and fun). No cooldown for now; watch it in a
  playtest. Setting `shockwaveDamageRatio` became the list `shockwaveDamageRatios`: **mention the rename in the next CHANGELOG.**
- 2026-10-31: **Quick Healing I/II and Deep Reserves** (Survival). Natural healing without saturation was slow for two
  reasons: the 4s timer, and it stops below 9 food icons (a full bar pays for only 1 to 1.5 hearts). So 3s / 2s plus a
  perk that heals down to 4 icons (first 7, user wanted less eating: from 4 icons, 2 cooked chickens or steaks fill the
  bar). No 1s tier: too strong (user).
- 2026-10-31: **Steady Healing I/II** (Survival): natural healing costs 25% / 50% less hunger, on top of the stomach
  multiplier. Free / Rank 10, cost 2/3.
- 2026-10-31: **Later skeletons and creepers, earlier Bonus Hearts.** Dev saves reached Rank 5 in about 9 minutes and
  Rank 10 in about 30, so skeletons came before the first night and before iron for a shield; the user met them before
  finding a first mine. Skeletons Rank 5 → 10, creepers 12 → 18 (skeleton elites follow, Rank 15). Rank points stay
  as they are: quick early rewards are fun. Bonus Heart I/II/III now Rank 5/10/20 (was 5/20/40): most valuable early.
- 2026-10-31: **Achievements tab with paid tips.** Vanilla's screen makes it hard to see everything and its descriptions often
  don't say how. One block per achievement, like the bestiary. Tips cost XP (points, like waypoints, so saving levels for
  enchanting isn't punished) so help is the player's choice and doesn't make things too easy; the free tip of the day doesn't
  name its achievement. Tip 1 also costs XP, because the free tip helps a player with none. Tips of done achievements are free.
  Dropped: an in-character "Old Adventurer" (the user wants practical how-to text). Every achievement has tips: mostly 1 for easy ones and up to 3 for hard ones,
  secret ones 1 or 2 (readable once done).
- 2026-10-31: **Tips checked against player guides.** Web research (mainly the Minecraft Wiki advancement guide) corrected about 40 achievements, e.g. Great View needs an
  ender pearl, Sticky Situation needs no wall, Over-Overkill needs far less height. Ideas it gave are in Ideas > UI.
- 2026-10-31: **Elites drop treasure and explorer maps.** About 1 in 10 elites, so it adds little to the drops (a map is a trip, not a resource). No guaranteed first map. Mansions from Rank 70 as a late challenge.
  Not on the bestiary page: elite bonus loot isn't listed there. Search radius starts at vanilla's chest default of 50 chunks because the search can freeze the server.
- 2026-10-31: **Tab buttons start fresh, K keeps your place.** Clicking a tab button (also the current one) resets that tab: detail page, scroll,
  filter, perk category. Closing and reopening the screen changes nothing, so a tip can be re-read after trying it. The screen reopens on the last tab.
- 2026-10-31: **0.6.0 released** (tag `v0.6.0`, Alpha): Achievements tab and tips, elite maps, Shockwave II/III, Quick Healing, Deep Reserves, Steady Healing,
  later skeletons and creepers, earlier Bonus Hearts, skill perks spread over the levels. Released before these were playtested (user's call).
- 2026-10-31: **0.7.0 released** (tag `v0.7.0`, Alpha): Keepsake I/II/III, Way Back, Faithful Friend, level-ups name new perks, install scripts.
  Released before the perks and level-up message were playtested (user's call).
- 2026-10-31: **Death is now the player's choice.** "No death penalty" wasn't fully true: vanilla's item drop stayed. The user's
  design: **Keepsake I/II/III** (armor / hotbar and offhand / everything, also XP, cost 1/2/3, free / Rank 5 / Rank 10), so kids can
  turn it off with cheap perks and seasoned players can skip them. Vanilla's drop stays the default. **Way Back** (5-minute trail to
  where you died) is a 1-point perk rather than free, to match. **Faithful Friend** (1 point): a pet that would die faints and comes back to you. It teleports to
  the owner, not home: the owner's chunk is always loaded, a bed's may not be, and a pet moved into an unloaded chunk could be lost.
- 2026-10-31: **Level-ups name new perks** in the existing action-bar message, no new toast.
- 2026-10-31: One-command install scripts (`install.sh`, `install.ps1`) from GitHub releases. They install Fabric API but not Fabric Loader (that has its own installer and only gets a hint). A Fabric API jar for another Minecraft version is renamed to `.disabled`, not deleted.
- 2026-10-31: **Elite Slayer goes to everyone who hit the elite**, with their guaranteed first shard, since that shard is tied to the milestone. Other loot and random shards stay
  with the killer. **The lowest nearby Rank keeps setting elite spawns**, even though a parent near a kid sees fewer elites: the user prefers it for now.
  Other co-op ideas (perks, Together milestones, Mentor) stay out for now.
- 2026-11-09: **Playtest feedback.** Balance feels good; Rank 30 is quite doable in the Overworld, after that progress stalls
  (idea: more exploration milestones, see Ideas). Waypoint XP cost is fine, no change. Avoiding fall damage with Double Jump or
  Ground Pound stays for now and is listed as a Known limitation (to improve later). Ground Pound's strength is fine for now.
  Confirmed in play: Quick Healing, Deep Reserves, Steady Healing (faster healing, but hunger drops quicker: a good trade), Shockwave, Rank pacing of spawns.
- 2026-11-09: **Way Back works when bought after the death** (user: nice for kids, who buy it once they need it). Buying it within
  5 minutes of a death (vanilla's time-since-death stat) starts the trail for the time left, which matches item despawn.
- 2026-11-09: **Gap after Rank 30: one named achievement per structure** (Explorer, Adventure tab), no "find N structures" counter
  (named + counter felt double; named ones push you to explore each one). Ten easy ones are tasks with no reward (1 Rank each):
  mineshaft, ruined portal, shipwreck, ocean ruin, desert pyramid, jungle temple, witch hut, igloo, pillager outpost, trail ruins.
  Three hard ones are goals with ½ heart (most players are near the heart cap by then): ocean monument, ancient city (only reach it),
  woodland mansion. Vanilla Eye Spy and Minecraft: Trial(s) Edition now also give ½ heart. Structures with their own vanilla
  advancement (stronghold, trial chambers, fortress, bastion, end city) get no PAM one. Vanilla `location` trigger with a
  `structures` predicate: you must stand inside a piece of the structure.
- 2026-11-09: **Foods eaten list** in the stomach tooltip on the Character tab (user's playtest: hard to keep track). Shows only foods
  already eaten, never the ones still missing (finding them is the fun), plus how many new ones until the next Gourmet milestone.
- 2026-11-09: **Atlas idea** (see Ideas, Exploration): kept on death for now (to revisit); every drawing item refills it
  (coal/charcoal, ink sac, glow ink sac), ink worth more so squids get an extra use; expensive at first, 3 perk tiers
  make it much cheaper. The Perks tab layout gets revised so long categories (Survival 23, Melee 17, Movement 16) can be split.
- 2026-11-09: **Atlas renamed Explorer's Journal** (fits the exploring feel, less technical). **The map lives outside the
  item** (user): losing the journal loses only the item, like dropping any item; a new journal shows your map again. This
  replaces "kept on death". **One shared map per server** (user: "everyone explores the same map", for now); joining maps per player was the alternative. **Overworld only** in the first version.
- 2026-11-09: **Foods eaten list as icons** (user: works, but plain text is not nice): the stomach tooltip shows the foods
  you ate as an item icon grid, 9 per row like the inventory, still only the foods already eaten.
  Confirmed in play: looks good, 2-3 rows fit the screen easily.
- 2026-11-09: **Playtest: journal perks, journal advancements and structure advancements confirmed** ("perks look good",
  the extra advancements and the named structure ones help). Markers: shared, only the owner (or an op) removes one, as built.
- 2026-11-09: **Journal playtest:** the map looks good and works well; ink cost feels good ("you can't endlessly explore,
  it pushes you to restock, and in co-op you share"), no change. The map in your hand shows when you look down (vanilla
  map behaviour): nice but sometimes in the way, left as is for now (see Ideas).
- 2026-11-09: **Journal recipe stays book + empty map + ink sac** (user: the compass and map make it a bit hard to get,
  but not too hard, which helps). Our recipes now show in the recipe book (recipe unlock advancements, no Rank).
- 2026-11-09: **Explorer's Journal slices 2 and 3 built** (user: "build slice 2 and 3, then I test the full package").
  Choices made without asking, to check in the playtest: markers are shared like the map (only the owner or an op
  removes one), 50 per player, only on drawn land, 9 vanilla icons; bed and last death are personal markers; hover shows
  distance + direction ("120 blocks north-east") to practise directions; zoom ½-4 pixels per block, remembered; the
  screen may look at any part of the shared map. Perks: Steady Hand and Wide View need chunks drawn (new per-player
  counter, earned by doing), Treasure Marks needs Rank 15 (when elites start dropping maps). Milestones: only
  Cartographer (1000 chunks) gives ½ heart; Dear Diary, Mapmaker and X Marks the Spot add Rank only. Structures on the
  map, the Nether and caves stay for later.
- 2026-11-09: **Explorer's Journal slice 1 built** (proposal accepted: item, ink, shared map, screen first; compass, markers,
  zoom, held-in-hand view in slice 2; perks and milestones in slice 3). Right-click opens a screen for now instead of the
  map in your hand (that's slice 2). Ink starts at 16 (the ink sac in the recipe), only the first journal in your
  inventory draws and pays, chunks someone else drew are free.
- 2026-11-09: **Compass shows your facing on the Atlas** (user): only with a compass in your inventory, otherwise a dot. A small
  reason to carry one more item. First ink numbers accepted for playtesting ("feels a lot, that's why there are perks").
- 2026-11-09: **Perks tab: icon grid** (option A over a Skills/General switch): categories as 20px icon tiles, 2 per row (room for
  16), name as a heading and tooltip, gold dot where a perk can be bought. **Survival split** into Health and Survival;
  **Exploration** category for Pathfinder and later the Atlas perks. Perk ids don't change, so nobody loses a perk.
- 2026-11-09: **Perks tab icon grid confirmed** in the user's playtest ("the perks and icons look really good").
- 2026-11-09: **Naming ([GLOSSARY.md](GLOSSARY.md)).** Game text says **advancements** (like vanilla), never achievements: the
  Adventure screen tab is now "Advancements" (code keeps `Achievements*`). Our group heading there is "Progressive Adventure"
  instead of "Milestones" (many of ours give no reward). "Mob types", not "kinds of mobs". **rank is lowercase** in game text,
  capital only at the start of a sentence or label ("Adventure rank: 12", "Spiders appear from rank 20"); README and the
  Modrinth text follow.
- 2026-11-09: **"Elite" everywhere** in game text instead of "Tough" (mob names "Elite Zombie", bestiary section "Elites"),
  so it matches Elite Slayer and the perk Tough Hide no longer clashes. Elite names are translated when shown, so existing
  elites change too. The Rank tooltip keeps "normal / goal / challenge" (vanilla's "task" is never shown to players).
- 2026-11-09: **Fishing perks round 2:** Campfire Catch (Fishing 5), Sunken Riches I/II/III (10/20/35) and Sea's Favor
  (50), see 3d. The user wanted treasure split into tiers so rare great things are possible while something special
  still comes often. Riches follow the open-water rule (Treasure Hunter covers them), 8% → 15% with Sea's Favor, which
  also halves the swim-up (beats the Lure III floor). A find gives treasure xp. Messages in a bottle use elite map rank
  rules. Waypoint Shards are now also a rare riches find (no longer elites only). Lava Fishing went to Ideas.
- 2026-11-09: **Mining XP by ore rarity:** a flat 3 XP per ore plus 1 per stone meant strip-mining coal and copper near
  the surface levelled as fast as going deep for diamonds. Now coal/copper/quartz/nether gold 3, iron/redstone/lapis 5
  (redstone and lapis aren't rare deep down), gold 8, emerald 10, diamond 12, ancient debris 20; natural deepslate 2.
  Obsidian and crying obsidian 10 (about 9 s each with a diamond pickaxe; placed obsidian is remembered so portals
  you built give nothing). Config `miningXpByBlock` (block id or `#tag`); `oreXp` stays as the fallback for other mods' ores. No
  message per ore (would show too often, and no other skill does it). Level curve unchanged until a playtest says otherwise.
- 2026-11-10: **0.8.0 released** (tag `v0.8.0`, Alpha): Explorer's Journal and its perks, Health and Exploration perk categories,
  Campfire Catch, Sunken Riches, Sea's Favor, Challenges and Skills tabs, walking/structure/harder advancements, Mining XP by ore,
  foods-eaten grid, shared Elite Slayer. Released with parts still on the playtest checklist (user's call: more testing later).
- 2026-11-29: **0.9.0 released** (tag `v0.9.0`, Alpha): Nether map in the Explorer's Journal, journal ink halved per chunk,
  tougher elites (health x2 to x3 with Rank, knockback resistance, 20% gear drops). Released before playtesting these (user's call).

- 2026-12-30: **Works with the other mods in `~/dev`** (Jurassic Cages, War Mod, Construction Mod), without needing them.
  Raptors unlock at Rank 15, the T-Rex, Spinosaurus and Mosasaurus at 35: a T-Rex bite (6 hearts) kills a new 5-heart player.
  Damage tagged `#minecraft:is_projectile` never counts as melee, so guns that hit instantly give no Melee XP. See
  [docs/mod-compatibility.md](docs/mod-compatibility.md).
- 2026-12-30: **0.10.0 released** (tag `v0.10.0`, Alpha): Minecraft 26.4.1. Frostbites (ranged zombies in snowy places) unlock at
  Rank 20 as their own group. They are not elites yet: elite zombies get a sword, and this one throws.
- 2026-12-30: **After 26.4:** Happy Camper (abandoned camp) and Ice Breaker (ice caves), both normal and rank only: enough hearts
  can be earned already. Spelunker stays at the three old caves, so it doesn't get harder for people working on it (0.10.0's text
  wrongly asked for ice caves too). Frost Arrows also freeze: vanilla's Freezing needs 7 s to build up before it hurts, so the
  perk freezes a mob at once and keeps Slowness for everyone. No throwing skill for ice balls (one small item). Snowball Fighter
  went to Ideas.
- 2026-12-30: **0.11.0 released** (tag `v0.11.0`, Alpha): the two achievements, Frost Arrows and the Spelunker text. Released before
  playtesting them (user's call).
- 2026-12-30: Also publish on CurseForge (automatic upload per release) and Planet Minecraft (by hand, after asking their staff
  whether AI-assisted code is allowed), because the Modrinth review is taking long.
- 2026-12-30: **Channel alpha -> beta** from the next release on: the user playtested it enough, and Alpha didn't work for the
  CurseForge upload. 0.11.0 is Beta on CurseForge, Alpha on Modrinth.
- 2027-01-01: **Sturdy IV–VII** (50/70/80/90%, 4/6/8/10 points, also armor): somewhere to spend leftover points late in the
  game. Each % is worth more than the last, so the rising price is fair.
- 2027-01-01: **Sturdy Bow and Sturdy Rod** (I–VII, same numbers), so every skill has a Sturdy perk; Sturdy Armor also covers
  shields. Left out: elytra (wearing out limits long flights), shears and brushes (cheap to replace).
- 2027-01-01: **Perk tiers share one row** in the Perks tab. Rejected: hiding the next tier until you own the one before (rows
  move on every purchase and reset, and kids don't see there is more) and rows that fold open (extra click).
- 2027-01-01: **Auras** (Tailwind, Guardian, Warm Hearth first). They also work on yourself at full strength, so playing alone
  isn't weaker; this replaces the earlier idea of no always-on buffs for being near a friend. No limit on how many are on
  (user's call): expensive instead, 5/8/12 points. The same aura from two players doesn't add up.
- 2027-01-01: **1.0.0 released** (tag `v1.0.0`), **channel beta -> release**: the user played it for a long time with their kids
  and finds it ready. New in it: auras, Sturdy up to 90%, Sturdy Bow and Rod, one row per perk.

## Playtest checklist

Built but not confirmed by the user's playtest yet; don't assume these work or feel right:
- **Auras (2027-01-01):** with two players and a pet: icons appear within 16 blocks and go a few seconds after walking away, the
  other player feels Tailwind, no flicker. Is it strong enough to notice and not too strong with several together? Are the
  three icons top right in the way? Test: `/pam kills`, `/advancement grant @s everything`.
- **Sturdy IV–VII and one row per perk (2027-01-01):** is the row clear to kids (name = next tier, pips = what you have)? Does a
  90% tool feel like a good reward for 34 points?
- **Dinosaur ranks (2026-12-30, needs Jurassic Cages):** raptors at 15 and giants at 35 feel right? None before that, also in
  new land. The unlock messages show only with Jurassic Cages installed.
- **Journal ink halved and Nether map (2026-11-29):** ink lasts twice as long (0.5 per new chunk). In the Nether the
  journal draws biome colours, see-through lava, fortress/bastion/ruined portal shapes; hover names them. Check: colours
  readable, lava seas look right (not everywhere, not missing), fortress shape matches the real bridges, markers and a
  respawn anchor in the Nether, back in the Overworld the old map and markers show again, the End shows the message.
- **Tougher elites (2026-11-29):** ×2 health (Rank 0) → ×3 (Rank 100), barely pushed back, gear drops 20% per piece.
  Only new spawns change. Test: `/pam elite zombie` at low and high rank; does it feel like a mini-boss but not unfair?
- **Happy Camper, Ice Breaker, Frost Arrows (2026-12-30):** `/locate structure #minecraft:abandoned_camp` and `/locate biome
  minecraft:ice_caves`, walk in: the achievement comes within a second. Frost Arrows (`/pam skill archery 6`): a spider or
  creeper shakes and gets hurt once more, a zombie only gets slower. Does it feel good, and is it not too strong on blazes?
- **Challenges round 2 (2026-11-10):** the Challenges tab in branches (movement, melee, danger, archery, shield, village).
  Bare Knuckles (fists on a zombie, not your first monster ever), Two for One (needs a weakened second monster or Wide
  Sweep), Quick Hands, Shockwave Combo (`/pam skill melee 30`, Shockwave perk, mace), Trick Shot, Skewered, Right Back at
  You / Payback / Arrow Wall (Deflect perk, skeletons; "Deflected Kills" in statistics).
- **Advancement order and the last harder advancements (2026-11-10):** the K screen's Advancements tab starts with Made It
  to Morning, then food, farming, exploring, hunting; Challenges grouped by kind (L screen: branches). Spelunker, Shopping
  Trip (`/summon villager` with a job, trade 5 jobs), Master Trader, Max Power (anvil two Sharpness IV books), World
  Atlas (`/pam chunks 5000`), Grand Network, Long Jump (not on a first trip), Elite Hunter (`/pam elite <mob>` for 8
  types), Perfect Parry ("Attacks Parried" in statistics).
- **Walking and Challenges (2026-11-10):** walking advancements in the Explorer branch (an old world with lots of walking
  gets several right away; vanilla's statistics screen shows Walk/Sprint distance). Challenges tab in L and in the K
  screen's Advancements list, with tips. Try: jump from 30+ blocks into water (Nailed the Landing; jumping onto land
  must not give it), 10 arrow hits in a row and a miss resetting it, `/pam elite zombie` with no armor on (Brave),
  `/effect give @s instant_damage` until one heart, then defeat a monster (Comeback), hit 5 hissing creepers ("Creepers
  Defused" in statistics). Untouchable, Ghost, Not a Scratch and Safe and Sound need real nights, bosses and raids.
- **Skills tab (2026-11-09):** a new "Skills" tab in the advancement screen (L) and a "Skills" heading in the K screen's
  Advancements tab. `/pam skill mining 15` gives "Miner" (normal), 30 "Expert Miner", 50 "Master Miner"; every skill at
  10 gives Jack of All Trades, at 25 All-Rounder. Levels you already had count when you join. Never two toasts at once.
- **Mining XP by ore rarity (2026-11-09):** a diamond or gold vein visibly moves the Mining bar on the Character tab,
  coal much less; mining deepslate fills it faster per block than stone. Natural obsidian gives XP, obsidian you
  placed yourself gives none. Does levelling deep feel better than near the surface?
- **Fishing perks round 2 (2026-11-09):** test with `/pam skill fishing 50`. Campfire Catch gives cooked cod/salmon
  and Fish Collector still counts raw ones; Sunken Riches finds (about 1 in 12 catches in open water, none in a small
  pond without Treasure Hunter) with chime and message; a Message in a Bottle map leads somewhere; Sea's Favor bites
  feel faster. Does 8% feel special but not too often?
- **Keepsake (2026-10-31):** die at each tier: I keeps armor, II also hotbar and offhand, III everything and XP (no orbs drop). Everything else drops as usual. Log out on the death
  screen, log back in, respawn: kept items are still there. Dying with `keepInventory` on doesn't duplicate anything. Leaving the End through its portal keeps everything.
- **Explorer's Journal (2026-11-09), still to check:** (confirmed: the map, drawing, the map in your hand, ink cost, the
  out-of-ink message, zoom, drag, placing a marker) recipe book shows the journal once you hold a map, book or ink sac;
  refilling (left adds as many as fit, right one, refuses when full); two players see each other's drawing and markers,
  and can't remove each other's markers; a new journal shows the old map. "Back to me"; compass arrow turns with you (also
  in your hand), without a compass a white dot. Right-click your marker removes it, undrawn land shows a message; bed,
  Waypoint Stones and last death show; hover says "N blocks north-east" in the right direction.
- **Screenshots (2026-11-09):** retake the Movement perks screenshot (Perks tab layout changed) and `tough_zombie.jpg` (now "Elite Zombie"; rename the file in README + Modrinth too).
- **Way Back (2026-10-31):** red trail visible and easy to follow, only you see it, stops within 4 blocks or after 5 minutes; death in the Nether: chat says another dimension, trail shows there.
  2026-11-09: die without the perk, respawn, buy it: the trail starts with the minutes left; buying it 5+ minutes after a death does nothing.
- **Shared Elite Slayer (2026-10-31, needs two players):** both hit a `/pam elite zombie`. The helper gets the toast, Rank, ½ heart and one shard in their inventory; the killer's drops are unchanged. A second elite gives the helper no extra shard.
- **Faithful Friend (2026-10-31):** wolf at low health killed by a mob, in lava and by a fall: it teleports to you, sits with hearts around it, message readable. Right-click stands it up. `/kill` kills it. A pet with the owner in another dimension dies as in vanilla.
- **New perk in level-up message (2026-10-31):** `/pam skill farming 5` shows "New perk: Replant"; long messages fit the action bar.
- **Tab reset (2026-10-31):** clicking any tab button, also the current one, goes back to that tab's start (mob and achievement pages close, scroll, filter
  and perk category reset, click sound on the current tab). K or Esc and reopening keeps everything, including the scroll on an achievement page.
- **Achievements tab (2026-10-31):** hover the Free tip button (tip of the day, same all day), scrolling and clicks hit the right block, Not done filter,
  `<`/`>` on a page, missing-list names read well (Balanced Diet, Adventuring Time, cat variants), buying spends XP and the tip shows at
  once, prices feel right, done achievements show tips for free.
- **Achievement tips (2026-10-31):** written from the game data, the mod's rules and general Minecraft knowledge; none tested in-game one by one.
  Checked against the Minecraft Wiki advancement guide on 2026-10-31. Still untested tricks: the armor stands in Mob Kabob (the wiki describes it from a
  development version), Star Trader's boat and lead, Two Birds' phantoms in boats, Great View's ender pearl.
- **Skill perk spread (2026-10-31):** a new world gets a perk from each skill often enough, with no long wait.
- **Melee skill, slice a (2026-10-26):** XP pace (Melee 10 ≈ 50 zombies?), no XP from spam-clicked weak hits.
  Attack speed noticeable at higher levels (`/pam skill melee 30`): cooldown bar fills faster, also for axes.
  Wide Sweep: other mobs in a sweep clearly take more. Without Careful Sweep a sweep hits your dog (vanilla); with it,
  never your dog, a villager or an iron golem.
  Hearty Kill heals on a hostile kill, only once when a sweep kills several. Perks tab: Melee category with
  "Any weapon" / "Sword" headings, scrolling and clicking still hit the right row; Second Wind and Hearty Kill
  under Survival. Character tab shows 7 skills. **Slice b:** Whirlwind (sneak + sweep) hits mobs behind you but not
  your dog or a cow; is the ring visible? Disarm: skeleton drops its bow and walks up; message readable. Heavy Swing
  knockback feels heavy, not silly. Sunder on an armored elite (`/pam elite zombie`): sparks/sound, next hits clearly
  stronger, armor back after 5 s. **Slice c** (Parry and Shield Bash work in singleplayer): Parry timing on a server
  with ping; Deflect: skeleton arrow flies back and hits it (aim OK at 10-20 blocks?). **Slice d:** Ground Pound (mace, jump or fall, press sneak):
  dive feels good, no fall damage, mobs pushed, no rubber-band on a server; not too low (2 blocks); water landing
  doesn't leave it "stuck" (next normal fall still hurts). Shockwave hurts mobs around a smash and a pound landing.
  Running Charge: sprinting spear charge clearly stronger, can knock a skeleton jockey off. Pinning Jab slows.
  Perk list: 5 Melee headings (Any weapon, Sword, Axe, Mace, Spear) scroll fine. **Review fixes:** Sturdy Weapon
  saves durability on a spear, mace and trident; Disarm clang. Open a mob page in the Bestiary, leave the world,
  open another: the grid shows. A Ground Pound onto a ladder, then a normal fall: fall damage again. Tridents: throw charge faster with Archery, thrown hits give
  Archery XP, Loyal Trident brings a plain trident back (a mixin failure would crash on the first throw).

- **Bestiary pages (2026-10-26):** click a tile → page; does the 3D model fit its box for big and small mobs
  (ghast, ender dragon, wither, slime, bat)? Do the sections fit the panel (long tips + 2 rows of drops + elite
  traits)? Drops load (server request) and look right (zombie: rotten flesh often, iron/carrot/potato rarely)?
  Exact chances at Expert, double loot at Master (test with `/pam kills zombie 100`). New-entry
  toast. Assist kills: two players hit a mob, both get the kill. Collections and Trait Collector granted, also
  on join for old saves.

- **Farming:** XP pace (30 wheat = level 2; Replant at level 5 = 100 harvests), Light Step,
  sweet berry XP, breeding XP + Rancher twins, Green Thumb. Axes on pumpkins/melons no longer
  give Woodcutting XP (fixed, check it).
- **Archery (3c):** test the perks with `/pam skill archery 40` (ops). XP pace, each perk.
  Steady Aim: helpful but not silly? Does the curving arrow look smooth on the client? Ricochet:
  does the bounce look and sound clear, and does the new arrow ever hit the first mob again?
- **Screen:** taller panel (250px) at the user's GUI scale; perk list scrolling.
- **Second perk round:** Treasure Sense trail + chime (not annoying?), Vein Miner, Cat's Eyes
  brightness (I/II noticeable, caves not fully bright?), Lumberjack/Timber, Orchard and Bird's Nest
  rates, Excavator plane direction, Path Maker, Relic Sense near a desert pyramid or trail ruins,
  Sturdy Weapon III, Forester (sapling appears?), Clear Cut (drops OK incl. Orchard apples, neighbouring trees
  untouched), Flint Finder. Ore Sense was moved into `BlockSense` (recheck it still works).
- **Fishing skill (2026-10-26):** cast a rod (a mixin failure would crash there). XP pace (Fishing 5 after ~25
  catches?), bites noticeably faster at higher levels (test with `/pam skill fishing 30`). Keen Eye bell audible and
  not annoying, Lucky more treasure, Double Catch, Treasure Hunter in a 1-block pond. Sunken Treasure and Fish
  Collector granted. Character tab shows Fishing with the next-perk tooltip.
- **Character tab, two columns (2026-10-26):** skills fit at the user's GUI scale, also with two rows of
  hearts? Hover tooltip readable (bonus, xp to next level, next perk)? Swimming perks now show under Survival
  (Deep Breath, Diver) and Movement (Swimmer).
- **Movement perks:** 10 category rows fit at the user's GUI scale? Each attribute
  perk noticeable? Double Jump: no forward dash when sprinting (push removed 2026-10-26), feels instant, no rubber-band
  on a server, no fall damage after it, off with elytra. Note it can be used to cancel any fall
  (jump just before landing): fun or too strong? Mantle: triggers on 2-block walls, not on fences,
  not on every hop up a block, smooth on a server? Shadow Step I: sneak past mobs closer than
  normal. II: mob gives up at 8+ blocks, message readable, hitting it re-aggros.
- **Defense perks:** reductions noticeable but not overpowered? Is 5/10 mob types the right gate?
- **Mob unlocks (v0.3a, quick `/pam` check OK):** does night 1 feel right (only zombies, fewer
  mobs)? Too empty → raise `lockedMobReplacementChance`. Unlock chat message and the "Next: ..."
  line on the Character tab.
- **Elites (v0.3b):** `/pam elite zombie` etc. Size, name on hover, gear by rank, drops only on
  player kill, XP, bonus loot, Elite Slayer milestone. Does normal-mob gear feel right?
- **Elite maps:** `/pam elitemap buried_treasure|trial_chambers|ocean_monument|woodland_mansion`. Does the map lead to the structure, is the
  name and icon right, and how long is the search (shown in chat), especially on a server and in new terrain? Are the
  rates right, and do too many mansion maps fail at 50 chunks?
- **Traits (v0.3c):** `/pam elite zombie frost` etc. Does each trait feel fair for kids?
- **Waypoints (v0.4a):** `/pam elite zombie` → shard drop (first kill always). Craft a stone,
  turn it on (name screen, shard cost), particles + floating name, texture looks OK? Second stone
  costs 2. Travel: list, costs, greyed out without XP, charge-up, cancel by getting hurt/walking
  away, landing spot, pets come along (sitting ones don't), Nether trip cost. Rename (sneak +
  empty hand), another player can't break your stone, breaking gives shards back. First Trip and
  Network milestones, Pathfinder discount. `/pam waypoint list/tp/remove`. Works on a server/LAN
  with two players?

- **Placed blocks:** placing and breaking a log/ore still gives no XP; dirt/stone now do. Log
  cabin next to a tree survives Timber. Old worlds load fine (dev server start checked).
- **Progress sync per tick:** XP bar/levels on the Character tab still update right away when mining
  and with Timber; skill XP kept after logging out right after mining, and after dying.
- **Stomach level 7:** with all 7 stomach milestones the Character tab tooltip shows 60% hunger drain.
- **Audit fixes:** with more than 10 hearts, get hurt, relog: health stays the same (log in twice after updating,
  the first one still heals). Die and respawn: full health. More than 20 hearts (e.g. `/pam` + Bonus Hearts):
  hearts on the Character tab overlap neatly, nothing drawn over the stomach line. Second Wind works in a
  second world opened after using it in another.
- **Audit fixes 2:** `/advancement revoke` takes hearts/Rank away right away. Replant, Harvester, Timber and
  Path Maker don't change blocks inside spawn protection (test on the dev server as a non-op). Path Maker 3×3 uses
  9 durability (less with Sturdy Shovel). `/pam elite spider leaping` is refused.

Confirmed 2026-10-26: the combat perks work well in a first playtest; Double Jump + Ground Pound with a mace is fun
and its damage felt fine (exact perks tested not recorded, so the Melee items above stay open).
Confirmed: Ore Sense, Replant, Harvester (requirements restored 2026-10-25). Clear Cut: leaves come down
smoothly. Archery draw speed: very fast at level 80, but fair for the grind it takes. General testing over time:
most things work well and feel good; balance needs more play time (see Open questions). 2026-11-09: a longer
playtest up to about Rank 30: balance feels good, waypoint XP cost fine.

Dropped (never released, so no old saves to migrate): owners of the old single Deep Breath / Fleet Foot perk,
owners of Timber without Lumberjack. Config overrides were checked on the dev server (empty file + defaults file,
override applied, typo warned).

## Open questions

- [ ] Perk balance: costs and point budget (playtest; 2026-11-09: feels good up to about Rank 30).
- [ ] Balance: hearts per milestone (early milestones give hearts quickly), Rank thresholds,
  elite chances, skill XP curves.
- [ ] **Fall damage can be avoided completely (2026-10-26, design question, not fixing yet; 2026-11-09: fine for now,
  listed as a Known limitation in README and the Modrinth description).** Double Jump resets
  fall distance (a jump just before landing cancels any fall), and Ground Pound with a mace cancels the landing
  damage of a dive started 2+ blocks up, even at the end of a huge fall. Together, a player with either perk never
  needs to fear heights. Fun, but it takes away a danger. Options: Double Jump only resets part of the fall (or
  only below some height); Ground Pound only protects the dive itself (fall distance from where it started);
  leave it as the reward for late perks (Rank 30, Melee 15).
- [ ] Ground Pound may get too strong later (2026-10-26; 2026-11-09 playtest: still fine): Double Jump + dive is fun and fine now, but watch it with
  Shockwave and big falls (its damage grows with the fall). Knobs: `shockwaveDamageRatios`, a fall cap for the bonus.

- 2026-11-09: **Harder advancements picked** (list in Ideas → Milestones and Rank). Rank only, and goals or challenges
  that need skill or come late, because Rank 30 is already easy. **Rule: two advancements never unlock at the same
  moment** ("just feels lame"), so no advancement that counts other advancements, and count thresholds must not line up
  with an existing one. Skills and Challenges each get their own advancement tab. Skills tab built first (see 3).
- 2026-11-10: **Walking and the Challenges tab built** (8b). Names changed where they clashed with perks: Soft Landing →
  **Nailed the Landing**, Steady Aim → **Sharpshooter**; Clean Sweep → **Safe and Sound** (too close to Careful Sweep).
  Defused dropped "none exploding" (a defeated creeper can't explode) and counts in a statistic so it survives logging out.
  Ghost allows short trips indoors (400 of ~545 seconds outside).
- 2026-11-10: **Last harder advancements and the order.** Bestiary Expert-on-10, Master-on-5 and 25 elites dropped (the
  first-discovery counts and Master Hunter cover them); the elite one became 8 mob types (Elite Hunter) because cave
  spiders never spawn as elites. Five Professions is called Shopping Trip in game. Challenges tab = skill challenges,
  grouped by kind (branches), not by difficulty; hard non-skill ones stay in their own category (World Atlas in
  Explorer). Perfect Parry joined the Challenges tab. The K screen lists siblings in a hand-made order (earlier first,
  related together) instead of alphabetically.
- 2026-11-10: **Challenges round 2:** Deflect challenges (Right Back at You, Payback 10 as a goal, Arrow Wall 5 in a row as
  the challenge: the user finds the timing harder than the count), Bare Knuckles, Two for One, Quick Hands, Trick Shot,
  Skewered, and Shockwave Combo now ("later" meant late game, not build later). Vanilla's "Return to Sender" name is
  taken, so Right Back at You. Challenges are branches by kind, each a chain from easy to hard.
- 2026-11-29: **Journal ink cost halved** (`journalInkPerChunk` 1 → 0.5, now a decimal): ink ran out much too fast,
  even with Steady Hand. Fractions carry over between chunks like Steady Hand's already did.
- 2026-11-29: **Nether map** in the journal: flat (biomes + lava + structures), not a slice at your height (user: that
  would be confusing). Lava partly see-through over the biome (user's idea). Structures drawn right away, even unseen
  (user: easier to find, on purpose). Same ink price for now (user may make it cheaper later: less to explore). The
  journal shows the world you're in; portal links and viewing the other world's map are later ideas.
- 2026-11-29: **Elites tougher, less gear.** They died almost as fast as normal mobs (+50% health ≈ one extra hit, and
  the bestiary damage bonus on top). Health now grows with Rank: ×2 at Rank 0 → ×3 at Rank 100 (config `eliteHealth`,
  a Ramp, replaces `eliteHealthBonus`: CHANGELOG note). Flat ×3 would be too hard for kids early on. New +0.5 knockback
  resistance so they feel heavy. Gear drop 100% → 20% per piece, weapon too. Existing elites keep their old stats.

## Roadmap

- **v0.1 (tag `v0.1.0`, first test version):** 5 starting hearts, 25 milestones
  granting hearts/stomach, metabolism, Mining/Woodcutting/Digging skills, bestiary
  damage modifier, config, `/pam` commands. Playtested: works well.
- **v0.2:** perk points + perk list above, Adventure screen (character, perks,
  bestiary tabs), keybind. Playtested: works (not tagged yet).
- **v0.2.x:** Farming skill, farming perks, Farmer milestones, Ore Sense, Deep Breath and Fleet
  Foot tiers, Defense perks.
- **v0.3a:** Rank-based mob unlocking. **v0.3b:** mob gear + elite mobs + elite loot.
  **v0.3c:** elite traits for high ranks.
- **v0.3.x:** Archery skill + perks; Movement and Swimming perk categories (Double Jump, Mantle,
  Shadow Step, ...).
- **v0.4a:** Waypoint Shards + Waypoint Stones, travel for XP, Pathfinder perk.
- **0.4.0 (tag `v0.4.0`, 2026-10-25):** first public release on Modrinth (Alpha), everything above.
  Not tagged separately: v0.2 and v0.3. What still needs a playtest is in the playtest checklist.
- **0.5.0 (tag `v0.5.0`, 2026-10-26):** Melee skill (all 4 slices, shield perks in Defense), Fishing skill,
  trident Archery, bestiary pages and collections, two-column Character tab. Released with much of it still on
  the playtest checklist (user's call).
- **Explorer's Journal (2026-11-09):** item, ink, shared map drawing, journal screen with zoom and markers, map in
  your hand, compass arrow, Steady Hand / Wide View / Treasure Marks perks, 4 advancements. Nether and caves later.
- **Next:** the rest of the playtest checklist, then other
  [Ideas](#ideas) (e.g. Well Fed). Structure and journal advancements for the Rank 30 gap are confirmed.
