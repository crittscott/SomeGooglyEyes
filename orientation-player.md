<!-- FIXED HEADER: not content. Do not edit, trim, or count toward the size limit. -->
> **Orientation snapshot, not a specification.** Describes the code as it currently is; the code wins on any disagreement. See CLAUDE.md Â§ Orientation files.
<!-- END FIXED HEADER -->

# Some Googly Eyes â€” player-facing behavior

`orientation-code.md` covers code structure.

Some Googly Eyes animates eyes on living entities, vanilla boats, heads, and eye-bearing items. Harvest eyes from mobs, customize them, and apply them with slime.

Artifacts target Minecraft 1.20.1 on Fabric and Forge. Fabric requires Fabric Loader 0.16.14 or newer and Fabric API 0.92.11+1.20.1 or newer. Forge requires Forge 47.4.10 or newer within the 47 release line. Both loaders require Java 17; GeckoLib 4.7.4 or newer is an optional client dependency. Clients and servers need the same network version.

## Mobs with eyes

Eligible mobs default to a 5% chance of eyes at spawn. Players receive eyes only from a Slimy Eye, and lose them on death, by shearing them off themselves, or to another player's Optometrist shears where that player could hurt them. The ender dragon is excluded. Converted mobs and players leaving the End keep their eyes.

A mob must have an enabled eye definition for its type and current life stage. A baby without a baby definition may gain eyes when it becomes an adult.

Pupils respond to gravity, movement, and head motion.

A sheared sheep's body eyes sit on its bare body until the wool regrows.

Eyed mobs occasionally blink, stare, look aside, or go cross-eyed. They may also react when:

- damaged by a player: 20 percent default chance to bulge;
- milked (cow, mooshroom, goat): bulge;
- sheared (sheep): bulge;
- showing affection (love mode, villager breeding, golem flowers, ocelot trust, taming): pupils swell;
- completing a villager or wandering-trader trade: swirl;
- healed, when the heal restores health: swirl, 200-tick default cooldown.

One expression plays at a time; all are cosmetic. Sleepers play nothing else; villagers close tan eyelids to a slit, others squint. Under any expression, a ramming goat squints, a skeleton drawing its bow, or a player drawing and holding one, closes the eye away from the bow arm, a swelling creeper's pupils rattle faster toward the blast, an angry mob's pupils turn red, and a screaming enderman's pupils throb.

## Obtaining eyes

### Killing with shears

Kill an eyed mob with a direct melee blow from shears for a default 25 percent chance to add one Googly Eye to its drops. A projectile or indirect kill does not qualify. Shears here and throughout mean vanilla shears or any item in the `c:shears` or `forge:shears` tag. A successful harvest costs one shears durability.

### Optometrist

Optometrist is a one-level, treasure-only shears enchantment; loot gives it only to shears and books. Right-click an eyed mob with Optometrist shears to remove its eyes without harming it. One Googly Eye drops, the shears lose one durability, and the standard shearing sound plays.

Harvested eyes keep effective iris/cornea colors and glow, not species or placement.

## Googly Eyes and Slimy Eyes

Hand views share one simulation per holder/hand. Server hurt/heal starts reach all viewers; any damage qualifies, busy expressions are not interrupted, and heal cooldown applies. First person uses eye-local down, third person world gravity. Frames/GUI animate independently; paired heads may cross-eye. GUI runs while paused; frames are 3x. Ambient-off keeps physics; global switches gate animation.

Worlds saved by the 0.8.2 release for Minecraft 1.20.1 open with their eyed mobs, eye items, and settings intact.

The shapeless eye-modifier recipe takes one Googly Eye and one modifier:

| Modifier | Result |
| --- | --- |
| Vanilla dye | Sets iris color |
| Glowstone dust | Forces glow on |
| Redstone dust | Forces glow off |
| Cobweb | Clears all appearance overrides |

Modifiers may be applied in successive crafting operations. Googly Eyes have no creation recipe; they must be harvested or taken from the creative menu.

Craft a Googly Eye with a slimeball to make a Slimy Eye; it keeps the eye's appearance and any name. Right-click an eligible, eyeless mob to apply it. The mob receives an arrangement from its own definition, with the item's appearance applied to every eye. A slime squelch plays, and the Slimy Eye is consumed unless the player is in creative mode.

An eyed mob or one without a definition for its current life stage refuses the item, and the click acts as usual. Harvest existing eyes before restyling a mob. Sneak-use a Slimy Eye on air to apply it to yourself; another player may also apply one to you, but only where server PvP is on and your teams permit it.

To take your own eyes off, sneak and right-click the air with shears. Optometrist shears do it cleanly; plain shears also cost you a bare-handed hit's worth of health even where PvP is off. Either way one Googly Eye drops, the shears lose one durability, and the shearing sound plays.

## Mob heads

Skeleton, wither skeleton, zombie, creeper, piglin, and player heads use their mob's eye layout. Forge also supports the Heads mod's configured heads and Twilight Forest's skull candles and trophies. Adding a candle by hand or dispenser keeps the eyes. Breaking the candle block returns its eyes on the vanilla skull. Hydra has its own trophy layout. An eyed mob's own head can inherit eyes from its death drop. Apply eyes with a Slimy Eye and harvest one with Optometrist shears. Both require build permission.

A broken eyed head's item keeps its eyes, listed in its tooltip, and restores them when placed. Head eyes settle under gravity and play synchronized idle expressions. Cross-eye requires a paired layout. GUI/framed/third-person held heads animate; ground/first-person heads rest; worn heads show none.

Vanilla boats, chest boats, and bamboo rafts start eyeless. Slimy Eyes apply two outward-facing eyes, one per side; Optometrist shears remove them and drop one eye for one durability. Eyes and applied appearance survive saves, not breaking into items. Successful use consumes boarding/cargo interaction. Boats use world gravity, owner motion, and ambient expressions; bundled eyes do not cross. Boat picker/admin editing and modded boats are unsupported.

## Checking a target

While holding either eye item, sneak and aim at a living entity, vanilla boat, or placed head to see whether it:

- can receive eyes now;
- already has eyes;
- supports eyes only at another life stage; or
- has no configuration.

The check answers for the crosshair target within reach. Client settings that hide eyes do not affect the result.

## Creative tab

The creative tab contains a Googly Eye, a Slimy Eye, and an Optometrist book. Creative eyes have no appearance overrides.

## Configuration

World settings are stored in:

```text
<world>/serverconfig/somegoogly-server.toml
```

Forge applies edits as soon as they reload the file; Fabric applies them at world start and on `/reload`. `googlyEyesEnabled` changes reach connected players immediately.

### Spawn and harvest

| Key | Default | Effect |
| --- | ---: | --- |
| `googlyEyesEnabled` | `true` | Master switch for the whole mod |
| `globalPercent` | `5` | Default spawn chance, 0â€“100 |
| `harvestOnKillPercent` | `25` | Shears-kill drop chance |
| `entityOverrides` | empty | Entity-specific spawn chances |

While `googlyEyesEnabled` is `false`, no mob rolls eyes, no client renders eyes on any mob or head, and eyes can't be applied or harvested. Eye data stays; automatic expressions pause, viewers refresh on resumption, and admin expressions remain available. The creative picker, an authoring tool, is exempt.

Overrides use `"entity-pattern,percent"`. Exact IDs take priority; otherwise the first matching wildcard is used.

```toml
entityOverrides = [
    "minecraft:zombie,100",
    "*:*_horse,50",
    "minecraft:*,5"
]
```

### Behaviors

| Key | Default | Effect |
| --- | --- | --- |
| `ambientBehaviors` | `true` | Enables idle expressions, on mobs and heads |
| `ambientMinTicks` | `200` | Minimum idle interval |
| `ambientMaxTicks` | `800` | Maximum idle interval |
| `ambientBehaviorPool` | blink, cross-eye, side-eye, stare | Idle expression choices |
| `growOnHitPercent` | `20` | Bulge chance after player damage |
| `growOnMilk` | `true` | Bulge after milking |
| `growOnShear` | `true` | Bulge after shearing |
| `loveOnAffection` | `true` | Love after an affection event |
| `angryEyes` | `true` | Red pupils for attacking or angry mobs |
| `squintOnSleep` | `true` | Sleep squint; villager lids |
| `squintOnRam` | `true` | Ramming goat squint |
| `winkOnAim` | `true` | One-eyed bow aim |
| `rattleOnSwell` | `true` | Creeper rattle |
| `pulseWhenCreepy` | `true` | Enderman pulse |
| `swirlOnTrade` | `true` | Swirl after a trade |
| `swirlOnHeal` | `true` | Swirl after healing |
| `swirlHealCooldownTicks` | `200` | Delay between healing swirls |

Expression IDs (`somegoogly:`): `blink`, `cross_eye`, `side_eye`, `stare`, `grow`, `love`, `swirl`, `color_change`.

`allowSpawnAll` (default `false`) gates `/sg spawnall`; use it only on a throwaway world, since force-spawning some mods' mobs (MineColonies, Create) can corrupt one. `spawnExcludedMods` (default `minecolonies`, `create`) and `spawnExcludedEntities` (default `iceandfire:dragon_egg`) list namespaces and ids that `/sg spawn` and `/sg spawnall` skip; removing the defaults risks the world.

### Client display

Client settings are stored in:

```text
config/somegoogly-client.toml
```

| Key | Default | Effect |
| --- | --- | --- |
| `disableGooglyEyes` | `false` | Hides all eyes |
| `disabledEntities` | empty | Hides listed entity IDs, and their heads |
| `disabledMods` | empty | Hides entities from listed namespaces, and their heads |

On Forge they apply as soon as the loader reloads the file; on Fabric they apply at game start. Invisibility also hides eyes.

## Datapacks and compatibility

Eye definitions belong at:

```text
data/<entity namespace>/eyes/<entity path>.json
```

Definitions set age-specific placements, appearance, and weighted variants. World start and `/reload` sync them to clients.

Definitions cover Minecraft, Ad Astra, Adorable Hamster Pets, AdventureZ, Alex's Mobs, Ars Elemental, Ars Magica: Legacy, Ars Nouveau, Artifacts, Autumnity, Critters and Companions, EvilCraft, Exotic Birds, Farming for Blockheads, Forbidden Arcanus, Friends & Foes, Hamsters Plus Lite, Ice and Fire Community Edition, Illager Invasion, Immersive Engineering, Iron's Spells 'n Spellbooks, Let's Do Alpine Whispers/Brewery/Furniture/Meadow/Vinery, Living Things, MmmMmmMmmMmm, Mowzie's Mobs, Naturalist, Occultism, Oh The Biomes We've Gone, Productive Bees, Regions Unexplored, Rotten Creatures, Shiny, Simply Cats, Supplementaries, Sushi Go Crafting, The Aether, The Aether II, The Bumblezone, Tiny Skeletons, Twilight Forest, Variants & Ventures, and WilderNature. Model changes may require placement adjustments.

The 991 eye drafts from `othersource/myassets` need in-game adjustment; see `docs/dumped-eyes.md` and its CSV.

All 77 Minecraft definitions cover 1.20.1, including player and armor stand; witch uses `[1.20.1,)`. Endermite, pufferfish, silverfish, tadpole, and tropical fish have none.

Undergarden 0.8.14: Nargoyle disabled; 17 enabled mobs. Dweller/Rotling/Gwib/Gwibling use side eyes; Scintling eyes follow stalk tips; Minion/Forgotten Guardian have one eye.

Ars Magica: Legacy 1.5.0: nine visible mobs have definitions; life, lightning, and water guardians are disabled, as is the mage with its empty renderer. Fire and nature guardians use side eyes. See `docs/ars-magica-legacy-eyes-testing.md` for placement notes and client checks.

Resource packs replace eye textures/item models. There is no JEI plugin.

## Creative eye picker

Picker and `/sg` require creative/operator level 2; rebind keys under **Options > Controls > Some Googly Eyes**.

| Key | Action |
| --- | --- |
| `K` | Toggle the picker |
| `V` | Choose or release the mob under the crosshair |
| `[` | Select previous model part |
| `]` | Select next model part |

While the picker is active, configured mobs display eyes regardless of spawn chance. A chosen mob is frozen, and the HUD and axis gizmo show the current editing state. Preview eyes show their colors and glow, with pupils centered. Releasing it or leaving the server restores its previous AI state. Only one player may edit a mob at a time.

### Workflow

1. Choose a mob with `V` or `/sg choose`.
2. Select an attachment with `[` and `]`, `/sg part <name|number>`, or `/sg list parts`.
3. Create an eye with `/sg create <x> <y> <z>`.
4. Edit it with `/sg move`, `/sg rot`, `/sg posrot`, and `/sg properties`.
5. Save it with `/sg save`; manage eyes with `/sg select`, `/sg dupe`, `/sg delete`, and `/sg list eyes`.
6. Manage arrangements with `/sg variant new`, `/sg variant <n>`, `/sg variant weight <w>`, and `/sg variant del <n>`.
7. Export with `/sg export` or `/sg exportall`.

Use `~` to leave a component unchanged in `move`, `rot`, and `posrot`. Switching away from an unsaved eye discards its edits.

`/sg export` writes the chosen definition into the world's `somegoogly-picker` datapack and reloads datapacks, at most once per player every 10 seconds; a definition too large to send, or one that would push the whole set past the sync limits, is refused.

`/sg exportall` writes all loaded definitions and session edits to:

```text
<game directory>/somegoogly-export/data/<namespace>/eyes/<entity path>.json
```

It does not change the world. Drafts persist per species and age until disconnect. Both exports replace authored ages, keep untouched (even disabled) ones, and declare the exact Minecraft version or the other mod's current minor-release range.

### Test mobs

`/sg spawn <entity type>` creates one persistent, frozen mob at the targeted block.

`/sg spawnall [namespace]` builds an audit grid for all available types, optionally restricted to a namespace. It overwrites blocks, has no undo, and is disabled by default; use it only in a disposable test world.

Both spawn commands skip the ender dragon, unsummonable entities, and configured exclusions, and place nothing another mod cancels. A namespace-restricted `/sg spawnall` reports each skipped type and why; `/sg spawn` suggests only types it would spawn.

Move or rotate the chosen mob with `/sg mob move <dx> <dy> <dz>` and `/sg mob rot <azimuth>`.

## Admin commands

`/sg admin` requires operator permission level 2 and creative mode. Aim at a living entity within about 20 blocks.

| Command | Effect |
| --- | --- |
| `/sg admin eyes <true|false>` | Toggles eyes |
| `/sg admin tint iris <r> <g> <b>` | Sets iris color |
| `/sg admin tint cornea <r> <g> <b>` | Sets cornea color |
| `/sg admin tint clear` | Clears color overrides |
| `/sg admin glow <on|off|config>` | Sets glow or restores the definition's value |
| `/sg admin behavior <id|random>` | Plays an expression |

Color channels range from 0 to 1.

## Limitations

- Applied player eyes are lost on death.
- Harvested items keep one appearance shared by all eyes, not each eye's separate appearance.
- Baby scaling, changing model variants, or updated third-party models may cause misplaced or missing eyes until their definitions are adjusted.
- GameTest totals are in `orientation-code.md`. Models, expressions, items/boats/heads, protection, exports, retracking, GeckoLib, and real-save migration require client checks.
