# Some Googly Eyes platform notes

Facts about platforms only this mod depends on, such as the behavior of mods it integrates with, in the same form as `platform-notes.md`: scoped to the version they were learned on, each ending with how it is known ([tested], [source], or [recalled]).

## Mods integrated with

### GeckoLib

- GeckoLib publishes no common artifact for 1.20.1. Common compiles against the Fabric artifact with `modCompileOnly`. Only `GeoRenderEvent` differs by loader. [tested]
- GeckoLib 5.4 runs `PerBoneRender` tasks after `RenderUtil.transformToBone`, which ends at the bone's pivot; GeckoLib 5.2 gave them the bone's frame at the model origin. A pose set in a renderer's `preRenderPass` (such as a model scale) is included. [GeckoLib source; tested on 1.21.11]
- GeckoLib 5.5 for 26.1 (on 26.1.1): `GeoRenderState.addGeckolibData` declares its value non-null; a null value stored for a ticket reads back as null through `getGeckolibData`. [declaration: compiled NullAway diagnostic; the null round trip is recalled and is what the existing layer relies on]
- GeckoLib's 26.1 branch: `GeoEntityRenderer.createRenderState(entity, partialTick)` is `@ApiStatus.Internal` and final, but not marked for removal. [source]

### Twilight Forest

- Twilight Forest's `AbstractTrophyBlock.use` always consumes the click, so an item's `useOn` never runs on a trophy unless the player sneaks. [recalled]

## For modkit

General facts about Minecraft 26.1.1, its loaders, or the build's libraries, learned here. The owner moves them into modkit's notes for this version, which render into `platform-notes.md`. None yet.
