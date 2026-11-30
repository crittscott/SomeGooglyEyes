# Some Googly Eyes platform notes

Facts about platforms only this mod depends on, such as the behavior of mods it integrates with, in the same form as `platform-notes.md`: scoped to the version they were learned on, each ending with how it is known ([tested], [source], or [recalled]).

## Mods integrated with

### GeckoLib

- GeckoLib publishes no common artifact for 1.20.1. Common compiles against the Fabric artifact with `modCompileOnly`. Only `GeoRenderEvent` differs by loader. [tested]
- GeckoLib for 1.21.1: `GeoRenderLayer.preRender` and `render` declare their `RenderType` parameter `@Nullable`, so overrides declare it nullable too. [compiled: NullAway override diagnostic]

### Witchery

- Witchery 0.5.40 (NeoForge, 1.21.1 and 26.1.2) uses identical builder geometry in both JARs. Its `AbstractGhostEntityRenderer` draws the ghost model itself and never dispatches render layers; the final `PoseStack.popPose` still holds the complete model pose and follows model animation. The 1.21.1 Fabric 0.3.7 renderer follows the same flow, but Spectre uses the older upright head (local y=-8..0 rather than 8..16). Nightmare retains its head as its first bare model-part root in 1.21.1 (`#0`); 26.1.2 exposes it as `head`. The active Werewolf renderer uses `werewolf.png`, not the differently laid-out `werewolf_grey.png`. [source: owner-authorized inspection of only the local Witchery JARs, model builders, renderers, and textures; not verified in game]

### Iron's Spells 'n Spellbooks

- Iron's Spells 'n Spellbooks 1.21.1-3.16.4: `SummonedSkeletonMultiRenderer` and `SummonedZombieMultiRenderer` extend the GeckoLib-based `HumanoidRenderer`, use it while `isAnimatingRise()` is true, then delegate to their package-private `vanillaRenderer` fields (`SkeletonRenderer` and `ZombieRenderer`). Those nested renderers are constructed inside the wrappers, so installing layers or enumerating parts only through the registered wrapper misses the normal rendering path. [source: owner-authorized bytecode inspection of the local Spellbooks jar; not tested in game]
- Iron's Spells 'n Spellbooks 1.21.1-3.16.4: the summoned skeleton uses `skeleton_mob.geo.json` and the summoned zombie uses `abstract_casting_mob.geo.json`. Both models' `head` bones have pivot `(0, 24, 0)` and the same vanilla-style head cubes as the 1.20.1 integration expects. [source: owner-authorized inspection of the local Spellbooks jar's model classes and geometry JSON; not tested in game]

### Undergarden

- Undergarden 0.9.7's ListModel classes expose individual positional roots: `#0` selects the head for Stoneborn, Sploogie, Rotwalker, and Rotbeast; the lower jaw for Muncher; the shell for Minion; and the body for Gwibling. [source: owner-authorized inspection of the project jar's field order and constructor bindings; tested: owner confirmed Stoneborn exposes `0` in the reduced 1.21.1 mod set]

### Twilight Forest

- Twilight Forest's `AbstractTrophyBlock.use` always consumes the click, so an item's `useOn` never runs on a trophy unless the player sneaks. [recalled]

## For modkit

General facts about Minecraft 1.21.1, its loaders, or the build's libraries, learned here. The owner moves them into modkit's notes for this version, which render into `platform-notes.md`. None yet.
