# Working together with our other mods

PAM, [Jurassic Cages](https://github.com/joelharkes/jurassic-cages), [War Mod](https://github.com/joelharkes/war-mod) and
[Construction Mod](https://github.com/joelharkes/construction-mod) are made to run together, in any combination. None of
them needs another one: no mod lists another in `depends`, and no code refers to another mod's classes.

Checked on 2026-12-30 (Minecraft 26.4.1) with all four in one game, and PAM on its own.

## Rules that keep it working

- **Same versions.** All four target the same Minecraft and Fabric API version. Update and release them together: one mod
  left behind stops the game from starting.
- **Own names.** Every id, network payload, key name and mixin method uses the mod's own ID or prefix.
- **Stackable mixins.** PAM and War Mod both change `FirstPersonHandsAndItemsRenderer.submitArmWithItem`. That works because PAM wraps one
  call and War Mod injects at the start and end. Never use `@Overwrite` or `@Redirect`: two mods can't do that in one place.
- **Vanilla tags and events instead of mod checks.** Other mods then work too.

## What depends on another mod being there

| Where | What | Without the other mod |
|-------|------|-----------------------|
| PAM `PamConfig.mobUnlocks` | Raptors unlock at Rank 15; T-Rex, Spinosaurus and Mosasaurus at 35. A T-Rex bite does 6 hearts and PAM players start with 5. | The ids are skipped, without a warning. The groups are never announced or shown as "Next". |
| PAM `MobUnlocks` / `NaturalSpawnerMixin` | Checks every spawn group, and newly generated land: dinosaurs spawn like animals. | Vanilla animals aren't in the list, so nothing changes. |
| PAM `Melee.meleeAttacker` | Damage tagged `#minecraft:is_projectile` is never melee. War Mod's bullets have no bullet entity, so the player looks like a direct attacker. | No vanilla melee damage has that tag. |

So: **new dangerous mob in Jurassic Cages** → add its id to `mobUnlocks`. **New instant-hit weapon in War Mod** → put its damage type in
`data/minecraft/tags/damage_type/is_projectile.json`.

## Known and accepted

- Logs in a building made with a blueprint count as natural for PAM, so chopping them gives Woodcutting XP. A blueprint costs at
  least the logs in it, so it isn't worth farming.
- Gun kills count for the bestiary, but guns have no PAM skill of their own.
- Elites keep their rank and extra health in and out of a cage.
