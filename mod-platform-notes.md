# Some Googly Eyes platform notes

Facts about platforms only this mod depends on, such as the behavior of mods it integrates with, in the same form as `platform-notes.md`: scoped to the version they were learned on, each ending with how it is known ([tested], [source], or [recalled]).

## Mods integrated with

### GeckoLib

- GeckoLib publishes no common artifact for 1.20.1. Common compiles against the Fabric artifact with `modCompileOnly`. Only `GeoRenderEvent` differs by loader. [tested]
- GeckoLib 5.4 runs `PerBoneRender` tasks after `RenderUtil.transformToBone`, which ends at the bone's pivot; GeckoLib 5.2 gave them the bone's frame at the model origin. A pose set in a renderer's `preRenderPass` (such as a model scale) is included. [GeckoLib source; tested on 1.21.11]
- GeckoLib 5.5.2 for 26.1.2: `GeoRenderState.addGeckolibData` declares its value non-null; a null value stored for a ticket reads back as null through `getGeckolibData`. [declaration: compiled NullAway diagnostic; the null round trip is recalled and is what the existing layer relies on]
- GeckoLib's 26.1 branch: `GeoEntityRenderer.createRenderState(entity, partialTick)` is `@ApiStatus.Internal` and final, but not marked for removal. [source]

### Ice and Fire CE

- Ice and Fire CE 2.2 (26.1.2): most mob renderers extend its `LegacyMobRenderer`, a plain `EntityRenderer` whose state extends `LivingEntityRenderState` but is filled without `LivingEntityRenderer.extractRenderState`. Its `submit` calls `setupAnim` on the shared model, snapshots the box pose for the deferred draw, then runs `LegacyEntityFeature`s (added with public `addLayer`) inside the model pose `LivingEntityRenderer` gives layers. The ghost overrides `submit` but ends with `super.submit`, so `LegacyMobRenderer` features still run for it. The cockatrice renderer extends `EntityRenderer` directly, draws static `ADULT_MODEL`/`BABY_MODEL`, and in 2.2.1 submits its model once through `LegacyMobRenderer.ModelPose.submit` inside the model pose; 2.2-beta.4 called `submitCustomGeometry` directly there. [source, 2.2-beta.4 and 2.2.1-bugfix]

### Uranus

- Uranus 3.0 (26.1.2): `BasicEntityModel`/`AdvancedEntityModel` are standalone classes, not vanilla `EntityModel`s, drawn with their own `renderToBuffer`; `AdvancedModelBox` still has `boxName`, `getParent()`, and `translateAndRotate(PoseStack)`, and `AdvancedEntityModel.getAllParts()` remains. [Ice and Fire CE 26.1.2 source; Uranus jar signatures]

### The Aether II

- The Aether II 1.0-alpha.4.2 targets Minecraft 26.1.2 and uses the `aether_ii` namespace. Its living mob renderers use standard `EntityModel` part trees. `MultiBabyModelRenderer` selects separate model instances for Taegores, Burrukais, and Kirrids; Moa also has separate adult and baby models. The three Burrukai presets use `BurrukaiModel`/`BurrukaiBabyModel`, including Arctic. Moa's adult eye texels are on `head_front`, a mirrored cube rotated about Y, rather than `head_main`. Skephid has eye texels on both vertical faces and the top of its rotated `head_r1` cube. Swet's translucent gel is drawn by a separate layer around the inner head. [source: `othersource/The-Aether-II-26.1-develop`, registry, renderers, models, biome presets, and textures; placements not verified in-game]

### Witchery

- Witchery 0.5.40 (NeoForge, 1.21.1 and 26.1.2) uses identical builder geometry in both JARs. Its `AbstractGhostEntityRenderer` draws the ghost model itself and never dispatches render layers; the final `PoseStack.popPose` still holds the complete model pose and follows model animation. The 1.21.1 Fabric 0.3.7 renderer follows the same flow, but Spectre uses the older upright head (local y=-8..0 rather than 8..16). Nightmare retains its head as its first bare model-part root in 1.21.1 (`#0`); 26.1.2 exposes it as `head`. The active Werewolf renderer uses `werewolf.png`, not the differently laid-out `werewolf_grey.png`. [source: owner-authorized inspection of only the local Witchery JARs, model builders, renderers, and textures; not verified in game]

### Twilight Forest

- Twilight Forest's `AbstractTrophyBlock.use` always consumes the click, so an item's `useOn` never runs on a trophy unless the player sneaks. [recalled]
- Twilight Forest's `EntityEvents.createSkullCandle` skips a sneaking player, so a candle click on a skull needs sneak released, including on a shared fake player. [source, 1.21.x branch]

## For modkit

General facts about Minecraft 26.1.2, its loaders, or the build's libraries, learned here. The owner moves them into modkit's notes for this version, which render into `platform-notes.md`. None yet.
