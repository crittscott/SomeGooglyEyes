<!-- FIXED HEADER: not content. Do not edit, trim, or count toward the size limit. -->
> **Orientation snapshot, not a specification.** Describes the code as it currently is; the code wins on any disagreement. See CLAUDE.md § Orientation files.
<!-- END FIXED HEADER -->

# Some Googly Eyes — build orientation

`build-guide.md` describes the shared build modkit manages. This file describes only what Some Googly Eyes adds to it: the mod's own `mod.gradle` files and the versions in `gradle.properties`.

## Mod additions

The root `mod.gradle` adds `geckolib_version` to `sharedModProperties`, so loader metadata declares the GeckoLib version the optional integration was built against, and gives every subproject GeckoLib's Cloudsmith Maven (`https://dl.cloudsmith.io/public/geckolib3/geckolib/maven/`).

GeckoLib is the optional render integration. It is compile-only everywhere, non-transitive, and never bundled. GeckoLib publishes no common artifact for 1.20.1, so `common` compiles against `geckolib-fabric` (`modCompileOnly`), whose API Forge's matches; each loader compiles against its own artifact and also loads it in development runs (`modLocalRuntime`), so the integration's gate and listener run there. Non-transitive keeps GeckoLib's declared dependencies from raising the API versions the build compiles against or, on Forge, loading second copies of the game's libraries.

Fabric has no native config parser, so `fabric/mod.gradle` adds NightConfig core and TOML with `implementation` plus Loom `include`: development and production both have the parser, nested in the production JAR.

`forge/mod.gradle` registers the Forge module's own Mixin config, `somegoogly-forge.mixins.json`, beside the common one the managed build registers. It declares Modrinth Maven (`https://api.modrinth.com/maven`), exclusively for the `maven.modrinth` group, and CurseMaven (`https://cursemaven.com`), exclusively for the `curse.maven` group. Through them it loads Heads and Twilight Forest in Forge development runs and GameTests only (`modLocalRuntime`), so their heads can be checked; the mod never compiles against or publishes either, and reaches Twilight Forest only through Mixins.

## Mod dependency versions

| Component | Exact version or coordinate | Build role |
| --- | --- | --- |
| GeckoLib | `software.bernie.geckolib:geckolib-<loader>-1.20.1:4.7.4` (`geckolib_minecraft`, `geckolib_version`) | Compile-only optional render integration: Fabric's artifact in common, each loader's own in that loader; development runs also load it (`modLocalRuntime`), never published |
| Heads | `maven.modrinth:heads:X7aPmbm0` (Heads 1.1.3 for Forge 1.20.1; `heads_version`) | Forge development runs and GameTests only (`modLocalRuntime`); never compiled against or published |
| Twilight Forest | `curse.maven:the-twilight-forest-227639:5468648` (Twilight Forest 4.3.2508 for Forge 1.20.1; `twilight_version`) | Forge development runs and GameTests only (`modLocalRuntime`); never compiled against or published |
| NightConfig | `com.electronwill.night-config:{core,toml}:3.8.3` (`nightconfig_version`) | Fabric TOML parser, nested in its production JAR |

## Artifact and runtime version declarations

| Subject | Declaration |
| --- | --- |
| Some Googly Eyes artifact | `mod_version` in `gradle.properties` (`0.8.3`) |
| GeckoLib | optional on every loader; `4.7.4` or newer when present (Fabric `suggests` `>=` and `breaks` `<` `geckolib_version`; Forge optional, client side, ordered after it) |
| Heads | optional on Forge, any version (`mods.toml`); never required |
| Twilight Forest | optional on Forge, any version (`mods.toml`); never required |
