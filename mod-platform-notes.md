# Some Googly Eyes platform notes

Facts about platforms only this mod depends on, such as the behavior of mods it integrates with, in the same form as `platform-notes.md`: scoped to the version they were learned on, each ending with how it is known ([tested], [source], or [recalled]).

## Mods integrated with

### GeckoLib

- GeckoLib publishes no common artifact for 1.20.1. Common compiles against the Fabric artifact with `modCompileOnly`. Only `GeoRenderEvent` differs by loader. [tested]
- GeckoLib 4.8.5 for 1.21.4: `GeoRenderLayer.preRender` and `render` declare their `RenderType` parameter `@Nullable`, so overrides declare it nullable too. [compiled: NullAway override diagnostic]

### Twilight Forest

- Twilight Forest's `AbstractTrophyBlock.use` always consumes the click, so an item's `useOn` never runs on a trophy unless the player sneaks. [recalled]

## For modkit

General facts about Minecraft 1.21.4, its loaders, or the build's libraries, learned here. The owner moves them into modkit's notes for this version, which render into `platform-notes.md`. None yet.
