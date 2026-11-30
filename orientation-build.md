<!-- FIXED HEADER: not content. Do not edit, trim, or count toward the size limit. -->
> **Orientation snapshot, not a specification.** Describes the code as it currently is; the code wins on any disagreement. See CLAUDE.md § Orientation files.
<!-- END FIXED HEADER -->

# Some Googly Eyes — build orientation

`build-guide.md` describes the shared build modkit manages. This file describes only what Some Googly Eyes adds to it: the mod's own `mod.gradle` files and the versions in `gradle.properties`.

## Mod additions

The root `mod.gradle` adds `geckolib_version` to `sharedModProperties`, so loader metadata declares the GeckoLib version the optional integration was built against, and gives every subproject GeckoLib's Cloudsmith Maven (`https://dl.cloudsmith.io/public/geckolib3/geckolib/maven/`).

GeckoLib is the optional render integration. It is compile-only everywhere, non-transitive, and never bundled. `common` compiles the integration against the `geckolib-common` artifact (`compileOnly`); each loader compiles its render-layer listener against its own artifact and also loads it in development runs (`runtimeOnly`), so the integration's gate and listener run there. Non-transitive keeps GeckoLib's declared dependencies from raising the API versions the build compiles against or, on the Forge-family loaders, loading second copies of the game's libraries.

Fabric has no native config parser, so `fabric/mod.gradle` adds NightConfig core and TOML with `implementation` plus Loom `include`: development and production both have the parser, nested in the production JAR.

`common/mod.gradle` substitutes `net.fabricmc:sponge-mixin` on common's compile classpath with the release NeoForge runs (`mixin_compile_version`). Later releases store `@Redirect`'s `at` as an array, which NeoForge's MixinExtras cannot read when the Twilight Forest Mixin applies; a strict version cannot win over Loom's own request, so the module is substituted before resolution.

`forge/mod.gradle` registers the optional `somegoogly-iceandfire.mixins.json` beside the common config the managed build registers; Fabric and NeoForge list the extra Mixin configs (`somegoogly-iceandfire.mixins.json`, `somegoogly-twilight.mixins.json`) in their metadata.

`neoforge/mod.gradle` declares Modrinth Maven (`https://api.modrinth.com/maven`), exclusively for the `maven.modrinth` group, and CurseMaven (`https://cursemaven.com`), exclusively for the `curse.maven` group. Through them it loads Heads and Twilight Forest in NeoForge development runs and GameTests only (`runtimeOnly`), so their heads can be checked; the mod never compiles against or publishes either, and reaches Twilight Forest only through Mixins.

## Mod dependency versions

| Component | Exact version or coordinate | Build role |
| --- | --- | --- |
| GeckoLib | `com.geckolib:geckolib-{common,fabric,forge,neoforge}-26.1.2:5.5.2` (`geckolib_minecraft`, `geckolib_version`) | Compile-only optional render integration in common and each loader; development runs also load the loader artifacts (`runtimeOnly`), never published |
| Mixin | `net.fabricmc:sponge-mixin:0.17.3+mixin.0.8.7` (`mixin_compile_version`) | Common's compile-only Mixin annotations, substituted to match NeoForge's runtime |
| Heads | `maven.modrinth:heads:BuDAyMnG` (Heads 4.0.0 for NeoForge 26.1.2; `heads_version`) | NeoForge development runs and GameTests only (`runtimeOnly`); never compiled against or published |
| Twilight Forest | `curse.maven:the-twilight-forest-227639:9417882` (Twilight Forest 4.9.3850 for NeoForge 26.1.2; `twilight_version`) | NeoForge development runs and GameTests only (`runtimeOnly`); never compiled against or published |
| NightConfig | `com.electronwill.night-config:{core,toml}:3.8.3` (`nightconfig_version`) | Fabric TOML parser, nested in its production JAR |

## Artifact and runtime version declarations

| Subject | Declaration |
| --- | --- |
| Some Googly Eyes artifact | `mod_version` in `gradle.properties` (`0.8.3`) |
| GeckoLib | optional on every loader; `5.5.2` or newer when present |
| Heads | optional on NeoForge, any version (`neoforge.mods.toml`); never required |
| Twilight Forest | optional on NeoForge, any version (`neoforge.mods.toml`); never required |
