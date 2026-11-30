# Some Googly Eyes platform notes

Facts about platforms only this mod depends on, such as the behavior of mods it integrates with, in the same form as `platform-notes.md`: scoped to the version they were learned on, each ending with how it is known ([tested], [source], or [recalled]).

## Mods integrated with

### GeckoLib

- GeckoLib publishes no common artifact for 1.20.1. Common compiles against the Fabric artifact with `modCompileOnly`. Only `GeoRenderEvent` differs by loader. [tested]
- GeckoLib for 1.21.8: `GeoRenderEvent.Entity.CompileRenderLayers` reaches each loader's listener as a raw type, so adding a layer to it is an unchecked call. GeckoLib fills `DataTickets.PARTIAL_TICK` on the render state before layers' `addRenderData` runs. [compiled: rawtypes and unchecked warnings; the ticket order is recalled]
- GeckoLib for 1.21.8: `getGeckolibData` is declared nullable, so a fixture or caller that requires the result asserts it first or states why it is present. [compiled: NullAway diagnostics]

### Twilight Forest

- Twilight Forest's `AbstractTrophyBlock.use` always consumes the click, so an item's `useOn` never runs on a trophy unless the player sneaks. [recalled]

## For modkit

General facts about Minecraft 1.21.8, its loaders, or the build's libraries, learned here. The owner moves them into modkit's notes for this version, which render into `platform-notes.md`. None yet.
