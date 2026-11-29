# Platform notes

Facts about how specific Minecraft versions, loaders, and libraries behave, learned the hard way. General rules belong in `CLAUDE.md` and `code-conventions.md`; this file holds what is true only of a particular platform. Nothing here is about one mod.

Every fact is scoped to the version it was learned on unless it says otherwise. Do not assume it holds on another version; check it when porting.

Each fact ends with how it is known:

- **[tested]**: a build, gametest, or in-game check depended on it.
- **[source]**: read from published source (Fabric API, a library, a JVM spec).
- **[recalled]**: from memory, unconfirmed. Treat as a hypothesis.

Upgrade the mark when a build or test settles a fact, and correct or delete a fact that turns out wrong.

## Minecraft

### Rendering

- 1.20.1 and 1.21.1 draw items immediately and have no use for item render state code; 1.21.4 and later use it. [tested on 1.20.1]
- 1.20.1: the render pose holds the view rotation `V = Rx(pitch) Ry(yaw + 180)`, and `cameraOrientation` is `Ry(-yaw) Rx(pitch)`. The true inverse of `V` is `cameraOrientation * Ry(180)`; without the 180 degree turn, pitch doubles instead of canceling. [tested in game; the matrices themselves are recalled]
- The view convention differs by version, so derive what each version's pose holds instead of copying a fix. 1.21.1, 1.21.4, and 1.21.8 pass `cameraOrientation`; 1.21.11 and later have been treated as world-space poses. [recalled]
- `PoseStack.mulPose(Quaternionf)` multiplies the top pose by the quaternion without modifying it, so a cached rotation can be passed every frame. [recalled]
- `ItemColor` is asked once per tinted quad, and `item/generated` makes a quad for each edge pixel run, so a tint callback can run dozens of times per item per frame. [recalled]

### Interaction and items

- 1.20.1: `Player.mayUseItemAt(pos, face, stack)` tests the block at `pos.relative(face.getOpposite())`. Callers pass the position next to the clicked block: `clicked.relative(face)`. [tested]
- 1.20.1: `ServerPlayer.canHarmPlayer` already includes the server's PvP setting. [tested]
- 1.20.1: the server swings the arm when the interaction result is `SUCCESS`, not `CONSUME`. Server paths return `CONSUME`. [recalled]
- `ItemStack.useOn` awards `Stats.ITEM_USED`, and `ServerPlayerGameMode.useItemOn` fires `ITEM_USED_ON_BLOCK`. A cancelled click event returns before both, so a handler that takes over must award them itself. [recalled]
- `LivingEntity.heal` is called without a health check by some vanilla code, for example horse regeneration. [recalled]
- `Player` overrides `LivingEntity.actuallyHurt` without calling super, so an injection on `LivingEntity` misses players. [tested]
- `dropCustomDeathLoot` and the loot table drop run only inside the `shouldDropLoot() && doMobLoot` gate in `dropAllDeathLoot`. A drop rolled by mod code is not covered by that gate. [tested]
- `LivingEntity.hurt` returns false on the client before `actuallyHurt`, and the client's trade menu uses `ClientSideMerchant`, not an `AbstractVillager`. [recalled]
- `ItemStack.isSameItemSameTags` is the 1.20.1 name; later versions need the component equivalent. [tested on 1.20.1]
- The name of `DamageSource.isDirect` appears to differ between release lines. [recalled]

### Data and block entities

- 1.21.x and later: the client ignores a block-entity data packet whose tag is empty (vanilla's handler and NeoForge's `onDataPacket` both check `isEmpty`), so state that clears to "save nothing" must still put something in the update tag or clients keep the old state. 1.20.1 behaves the same: an empty update tag reaches its client as no tag, which the client skips. [recalled; head-shearing fix tested in game on 1.21.1/1.21.4]
- 26.1.2: `ClientboundBlockEntityDataPacket.create(blockEntity)` carries `getUpdateTag`, and the client applies it with `loadWithComponents` on a `TagValueInput`, so a test can replay an update on a detached copy of the block entity that way. [recalled]
- 1.20.1: `BlockItem` merges a stack's `BlockEntityTag` into the block entity and calls `load`, and heads are not an op-only block entity. A creative player needs no operator rights to supply that NBT, so a `load` that keeps a whole compound stores and rebroadcasts whatever was sent. [recalled]
- 26.1.2: Minecraft's own classes are null-annotated for NullAway: `LivingEntity.getAttribute` and `BlockEntity.loadStatic` are declared nullable, so a GameTest fixture that requires the result asserts it first; `ItemStack.get` for a component is likewise declared nullable, and `Identifier.equals` declares its argument non-null, so a possibly absent identifier is compared through `Objects.equals`. [compiled: NullAway diagnostics]
- 26.1.2: `PackMetadataSection` takes a description and an `InclusiveRange<PackFormat>` of supported formats, and `PackMetadataSection.SERVER_TYPE` is the data-pack `MetadataSectionType` whose `name()` is `pack` and whose `codec()` writes the section; `WorldVersion.packVersion(PackType)` returns a `PackFormat`. [recalled; the format accessor is compiled in this checkout]
- A non-special recipe needs an unlock advancement, or `doLimitedCrafting` blocks it and the recipe book never offers it. The path is `data/<ns>/advancements/recipes/...` on 1.20.1 and uses the `advancement` directory on later versions. [tested on 1.20.1]

### Deprecations retained

- 26.1.2: `Mth.getSeed(Vec3i)`, `Enchantment.isSupportedItem`, the `RegistryFriendlyByteBuf(ByteBuf, RegistryAccess)` constructor, `AgeableMobRenderer`, `Item.appendHoverText`, and `BlockEntity.removeComponentsFromTag(ValueOutput)` are deprecated on common's compile classpath, and each still compiles for every loader of this checkout. [compiled: deprecation warnings]
- 26.1.2: vanilla's age-swapping mob renderers still extend `AgeableMobRenderer`, which holds their separate adult and baby models; `Item.appendHoverText` still adds an item's own tooltip lines; and vanilla still calls `removeComponentsFromTag` to strip item-carried data from a block entity's saved form. [recalled]

### Commands

- 1.20.1: a distant command spawn can return true from `tryAddFreshEntityWithPassengers` while an immediate `getEntity(UUID)` does not return that entity. Treating this lookup as an insertion failure discards accepted distant spawns. [tested in game: fixed-distance cutoff in Minecraft and Animania authoring grids; diagnostic confirmed this branch]
- Brigadier evaluates `requires` at parse time for each execution, but the client's copy of the tree is only resent on login, reload, and permission change, not on `/gamemode`. Mutable state in `requires` gives stale tab completion. [recalled]
- `StringArgumentType.word()` stops at `:`, and `FloatArgumentType` accepts a dot only, whatever the locale. [recalled]

### Text

- `Component.translatable` sends only the key, and the receiver resolves it. A client without the mod sees the raw key; use `translatableWithFallback`. [tested]
- Lang files may not be available on a dedicated server under Forge, so resolving a lang key at reload time can yield the raw key. [recalled]

## Forge

- 1.20.1: `LivingDropsEvent` fires after the loot gate in `dropAllDeathLoot`, whatever `doMobLoot` says, because it also carries equipment drops. A listener must check the game rule itself. [tested]
- 1.20.1: `LivingDamageEvent` fires from both `actuallyHurt` implementations. `LivingHealEvent` fires before the heal. [tested]
- 1.20.1: `ForgeEventFactory.onLivingConvert` is patched into the hand-built lightning conversions, so `LivingConversionEvent` covers them. [tested]
- 1.20.1: `TradeWithVillagerEvent` is posted from `AbstractVillager.notifyTrade`. [tested]
- 1.20.1: `onPlayerDestroyItem` is called from `Player.interactOn` and similar callers, not `hurtAndBreak`. A cancelled interaction that breaks a tool must call it itself. [tested]
- 1.20.1: `RightClickBlock` fires before vanilla's spectator check; so does `EntityInteractSpecific`. [recalled]
- 1.20.1: `EntityInteractSpecific` fires before an armor stand's own `interactAt`. [tested]
- 1.20.1: `getPersistentData` has no non-creating read. [recalled]
- 1.20.1: `SimpleChannel` prepends a one-byte handler index to the encoded body, which counts against the vanilla packet limit. `IndexedMessageCodec.consume` validates packet direction before decoding. [settled during review; not re-verified]
- 1.20.1: a loot modifier is the normal way to change existing loot, because Forge has no way to add a function to an existing pool. [recalled]
- 1.20.1: `AddLayers.getRenderer` casts generically and throws `ClassCastException` for non-living renderers. Walk `EntityRenderDispatcher.renderers`, widened by an access widener, instead. [tested]
- There is no Forge `FakePlayer` after 1.20.1.
- 26.1.2: `GameTestHelper.makeMockServerPlayerInLevel` is marked for removal on the Forge GameTest classpath; with no Forge `FakePlayer`, it is the server player Forge GameTests can create. [compiled: removal warnings]
- 26.1.2: `EntityRenderersEvent.AddLayers.getModelTypes()` lists the player-model types that have player and mannequin renderers, so `getPlayerRenderer` and `getMannequinRenderer` for a listed type are non-null although declared nullable. [recalled]
- NeoForge 26.1.2: `EntityRenderersEvent.AddLayers.getSkins()` and `getEntityTypes()` list the keys of the event's renderer maps, so `getPlayerRenderer`, `getMannequinRenderer` and `getRenderer` for a listed key are non-null although declared nullable. [recalled]

## Fabric

- `ServerLivingEntityEvents.MOB_CONVERSION` fires only from `Mob.convertTo`. On 1.20.1 villager-to-witch and pig-to-zombified-piglin lightning conversions, and the mooshroom shear, build the new mob by hand and need their own hook. The villager path ends in `addFreshEntityWithPassengers`, the pig path in `addFreshEntity`. [tested]
- `ClientPacketListener`'s send-command methods are injected and run through the client dispatcher, so calling `sendCommand` from a client command recurses without end. To reach the server from a client command, throw one of the two exception types Fabric forwards, such as `BUILT_IN_EXCEPTIONS.dispatcherParseException()`. [source]
- Fabric API's client-command merge (`ClientCommandInternals.copyChildren`, all versions through 26.x) adds each copied node to the received server tree before copying its children. When the server also sends that root literal, Brigadier's same-name merge keeps the server node and the client subtree is attached to a discarded copy, so chat parsing and completion lack it while execution through Fabric's own dispatcher is unaffected. Add whole client trees to `ClientPacketListener.getCommands()` after `handleCommands` instead. [source]
- `UseEntityCallback` fires for both the positioned and the plain interaction packet. [source]
- The use callbacks fire before vanilla's spectator check. [recalled]
- Fabric API loads mod language files on the server, so `Language.getInstance()` can supply fallback text there. [source]
- `ServerLifecycleEvents.SYNC_DATA_PACK_CONTENTS` is the counterpart of Forge's `OnDatapackSyncEvent` and fires per player on reload; `END_DATA_PACK_RELOAD` is the once-per-reload signal. [tested]
- `getAttachedOrCreate` on a persistent attachment makes a read write to the save. Use `getAttached` for reads. [tested]
- For a tracking broadcast, build one packet with `ServerPlayNetworking.createS2CPacket` and send it with `ServerChunkCache.broadcastAndSend`, the mechanism Forge's `TRACKING_ENTITY_AND_SELF` uses. [tested]
- 26.1.2: `ServerChunkCache` has no `broadcastAndSend`; the tracking-and-self send is `sendToTrackingPlayersAndSelf(Entity, Packet)`, and Fabric API names the packet factory `createClientboundPacket`. [compile error for the old name; new name recalled]
- 26.1.2: `EntityTrackingEvents.START_TRACKING` fires at the tail of `ServerEntity.addPairing` (fabric-networking-api-v1 `ServerEntityMixin` at Fabric API 0.155.3+26.1.2, `@At("TAIL")`), after the entity's spawn packet is sent, so a packet about the entity sent from it reaches a client that already has the entity. `STOP_TRACKING` fires at the head of `removePairing`. [source]
- `ClientPlayConnectionEvents.JOIN` passes the live `ClientPacketListener`; use it instead of looking one up. [tested]
- A login query reply can carry a version, which distinguishes a version mismatch from a missing mod. [tested]
- Fabric API 0.155.3+26.1.2: networking classes use `createClientboundPacket`, packet contexts expose `packetListener()`, and `PayloadTypeRegistry` uses `clientboundPlay`, `serverboundPlay`, `clientboundConfiguration`, and `serverboundConfiguration`. [source]
- Fabric API 0.155.3+26.1.2: `SYNC_DATA_PACK_CONTENTS` passes `(player, joined)` and fires for joining players as well as successful reloads. [source]
- 26.1.2: the Fabric API of this checkout deprecates `AttachmentRegistry.builder()`, which still registers a persistent attachment. [deprecation: compiled; the registration is tested by the persistence GameTests]
- 26.1.2: the night-config on the Fabric classpath deprecates `UnmodifiableConfig.valueMap()`; it still returns the table's key-value view. [deprecation: compiled; the view is recalled]
- Fabric API 0.155.3+26.1.2: `UseEntityCallback`'s hit-result parameter is declared non-null to NullAway, yet Fabric fires the callback without a hit result for an ordinary entity use and with one only for a precise interaction such as an armor stand's. [declaration: compiled NullAway diagnostic; the null call is recalled]

## Mixin

- In a multi-target `@Mixin({A.class, B.class})`, every injection must exist on every target. A method only `A` declares fails at launch, so split the class. [reasoned, not run]
- An injector with a method list counts matches across the list, so a name absent on one loader does not fail `defaultRequire: 1` while another name matches. [tested]
- `@Pseudo` tolerates a missing target class only, not a missing method in a class that exists. [recalled]
- A Mixin config's package may hold only Mixins. [tested]
- `require`, not `@Pseudo`, decides what a miss does. A config with `required: false` and `defaultRequire: 0` lets an optional integration degrade to nothing. [tested]
- Fabric's `sponge-mixin` 0.17.4 and later declare `@Redirect`'s `at` as `At[]`, so javac stores it as an array; 0.17.3 and earlier declare a single `At`. MixinExtras 0.5.4 casts that value to one annotation and throws `ClassCastException` while preparing the target class, so code compiled against the newer annotations fails on a runtime with MixinExtras 0.5.4. [observed in a NeoForge GameTest crash; `at()` type read from the cached Mixin jars]
- Loom requests `net.fabricmc:sponge-mixin` directly on a module's compile classpath, so a `strictly` version for it fails resolution; only a dependency substitution changes the version compiled against. [build failure observed]

## Architectury and Loom

- 26.1.2: every loader builds with `loom-no-remap` and runs on unobfuscated Mojang names, so no Mixin config names a `refmap`, no build script names or excludes one, and no Mixin annotation processor runs. Common Mixins compile in `common/src/main/java` and target the pinned names directly. Remapped versions differ (a common refmap may be needed for Fabric there), so do not copy their refmap setup here. [source: active build scripts and Mixin configs]
- `@ExpectPlatform` needs a per-loader class, so its one-line forwarding is forced. [tested]
- 26.1.2: the no-remap build uses one common access widener. Fabric injects it into `shadowJar` with `loom.injectAccessWidener`; Forge and NeoForge convert it on their Shadow tasks through `loom.getForge().convertAccessWideners` and `loom.getNeoForge().convertAccessWideners`. There is no `remapJar` task. [source: active loader build scripts; owner reports successful builds, production rules not independently inspected]
- GeckoLib publishes no common artifact for 1.20.1. Common compiles against the Fabric artifact with `modCompileOnly`. Only `GeoRenderEvent` differs by loader. [tested]

## Libraries and other mods

- Witchery 0.5.40 (NeoForge, 1.21.1 and 26.1.2) uses identical builder geometry in both JARs. Its `AbstractGhostEntityRenderer` draws the ghost model itself and never dispatches render layers; the final `PoseStack.popPose` still holds the complete model pose and follows model animation. The 1.21.1 Fabric 0.3.7 renderer follows the same flow, but Spectre uses the older upright head (local y=-8..0 rather than 8..16). Nightmare retains its head as its first bare model-part root in 1.21.1 (`#0`); 26.1.2 exposes it as `head`. The active Werewolf renderer uses `werewolf.png`, not the differently laid-out `werewolf_grey.png`. [source: owner-authorized inspection of only the local Witchery JARs, model builders, renderers, and textures; not verified in game]

- The Aether II 1.0-alpha.4.2 targets Minecraft 26.1.2 and uses the `aether_ii` namespace. Its living mob renderers use standard `EntityModel` part trees. `MultiBabyModelRenderer` selects separate model instances for Taegores, Burrukais, and Kirrids; Moa also has separate adult and baby models. The three Burrukai presets use `BurrukaiModel`/`BurrukaiBabyModel`, including Arctic. Moa's adult eye texels are on `head_front`, a mirrored cube rotated about Y, rather than `head_main`. Skephid has eye texels on both vertical faces and the top of its rotated `head_r1` cube. Swet's translucent gel is drawn by a separate layer around the inner head. [source: `othersource/The-Aether-II-26.1-develop`, registry, renderers, models, biome presets, and textures; placements not verified in-game]

- 26.1.2: vanilla's `LivingEntityRenderState` has no `partialTick` field (common compile failed on it), though NeoForge-built mods such as Ice and Fire CE read `state.partialTick`, so it comes from NeoForge. [tested for vanilla; NeoForge origin inferred from source]

- Guava `MapMaker().weakKeys()` compares keys by identity and holds values strongly, so a value that references its own key keeps the entry alive. [recalled]
- 26.1.2: NullAway 0.14.4 runs under Error Prone 2.53.0 on JDK 25 with `AnnotatedPackages=com.github.crittscott.somegoogly`, `AcknowledgeRestrictiveAnnotations=true`, and `CheckContracts=true`, checking production and GameTest sources against JSpecify `@Nullable`. [tested: Analyze before the NullAway carry]
- 26.1.2: JetBrains `@Contract("null -> false")` is on common's compile classpath without a new dependency, and with `CheckContracts` NullAway checks the predicate and narrows its argument at callers. [recalled from 1.20.1, 1.21.1, 26.1 and 26.1.1, where it was tested]
- 26.1.2: `Identifier` keeps its namespace and path in private final `String` fields, so the fixed IDs held by the behavior enums have immutable state despite lacking Error Prone's `@Immutable`. [recalled]
- GeckoLib 5.5.2 for 26.1.2: `GeoRenderState.addGeckolibData` declares its value non-null; a null value stored for a ticket reads back as null through `getGeckolibData`. [declaration: compiled NullAway diagnostic; the null round trip is recalled and is what the existing layer relies on]
- Maven `VersionRange` reads a bare version as a soft recommendation that matches everything, so it is not a drop-in reader for data where a bare version means an exact one. [recalled]
- GeckoLib's 26.1 branch: `GeoEntityRenderer.createRenderState(entity, partialTick)` is `@ApiStatus.Internal` and final, but not marked for removal. [source]
- Twilight Forest's `EntityEvents.createSkullCandle` skips a sneaking player, so a candle click on a skull needs sneak released, including on a shared fake player. [source, 1.21.x branch]
- Twilight Forest's `AbstractTrophyBlock.use` always consumes the click, so an item's `useOn` never runs on a trophy unless the player sneaks. [recalled]
- GeckoLib 5.4 runs `PerBoneRender` tasks after `RenderUtil.transformToBone`, which ends at the bone's pivot; GeckoLib 5.2 gave them the bone's frame at the model origin. A pose set in a renderer's `preRenderPass` (such as a model scale) is included. [GeckoLib source; tested on 1.21.11]
- Uranus 3.0 (26.1.2): `BasicEntityModel`/`AdvancedEntityModel` are standalone classes, not vanilla `EntityModel`s, drawn with their own `renderToBuffer`; `AdvancedModelBox` still has `boxName`, `getParent()`, and `translateAndRotate(PoseStack)`, and `AdvancedEntityModel.getAllParts()` remains. [Ice and Fire CE 26.1.2 source; Uranus jar signatures]
- Ice and Fire CE 2.2 (26.1.2): most mob renderers extend its `LegacyMobRenderer`, a plain `EntityRenderer` whose state extends `LivingEntityRenderState` but is filled without `LivingEntityRenderer.extractRenderState`. Its `submit` calls `setupAnim` on the shared model, snapshots the box pose for the deferred draw, then runs `LegacyEntityFeature`s (added with public `addLayer`) inside the model pose `LivingEntityRenderer` gives layers. The ghost overrides `submit` but ends with `super.submit`, so `LegacyMobRenderer` features still run for it. The cockatrice renderer extends `EntityRenderer` directly, draws static `ADULT_MODEL`/`BABY_MODEL`, and in 2.2.1 submits its model once through `LegacyMobRenderer.ModelPose.submit` inside the model pose; 2.2-beta.4 called `submitCustomGeometry` directly there. [source, 2.2-beta.4 and 2.2.1-bugfix]
