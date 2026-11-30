<!-- FIXED HEADER: not content. Do not edit, trim, or count toward the size limit. -->
> **Orientation snapshot, not a specification.** Describes the code as it currently is; the code wins on any disagreement. See CLAUDE.md § Orientation files.
<!-- END FIXED HEADER -->

# Some Googly Eyes — build orientation

`build-guide.md` describes the shared build modkit manages. This file describes only what Some Googly Eyes adds to it: the mod's own `mod.gradle` files and the versions in `gradle.properties`.

## Mod additions

The root `mod.gradle` adds `geckolib_version` to `sharedModProperties`, so loader metadata declares the GeckoLib version the optional integration was built against, and gives every subproject GeckoLib's Cloudsmith Maven (`https://dl.cloudsmith.io/public/geckolib3/geckolib/maven/`).

GeckoLib is the optional render integration. It is compile-only everywhere, non-transitive, and never bundled. `common` compiles the integration against the `geckolib-common` artifact (`modCompileOnly`); each loader compiles its render-layer listener against its own artifact and also loads it in development runs (`modLocalRuntime`), so the integration's gate and listener run there. Non-transitive keeps GeckoLib's declared dependencies from raising the API versions the build compiles against or, on Forge and NeoForge, loading second copies of the game's libraries. GeckoLib's Mixins need MixinExtras, which this Forge does not ship, so `forge/mod.gradle` also loads `mixinextras-forge` in development runs (`localRuntime`, not a mod dependency, because remapping would strip the common classes it nests).

Fabric has no native config parser, so `fabric/mod.gradle` adds NightConfig core and TOML with `implementation` plus Loom `include`: development and production both have the parser, nested in the production JAR.

`neoforge/mod.gradle` declares Modrinth Maven (`https://api.modrinth.com/maven`), exclusively for the `maven.modrinth` group, and CurseMaven (`https://cursemaven.com`), exclusively for the `curse.maven` group. Through them it loads Heads and Twilight Forest in NeoForge development runs and GameTests only (`modLocalRuntime`), so their heads can be checked; the mod never compiles against or publishes either, and reaches Twilight Forest only through Mixins, in the optional `somegoogly-twilight.mixins.json` that NeoForge's metadata registers.

## Mod dependency versions

| Component | Exact version or coordinate | Build role |
| --- | --- | --- |
| GeckoLib | `software.bernie.geckolib:geckolib-{common,fabric,forge,neoforge}-1.21.1:4.7.4` (`geckolib_minecraft`, `geckolib_version`) | Compile-only optional render integration in common and each loader; development runs also load the loader artifacts (`modLocalRuntime`), never published |
| MixinExtras | `io.github.llamalad7:mixinextras-forge:0.4.1` (`mixinextras_version`) | Forge development runs and GameTests only (`localRuntime`), for GeckoLib; never bundled |
| Heads | `maven.modrinth:heads:ujWQDDXJ` (Heads 2.1.1 for NeoForge 1.21.1; `heads_version`) | NeoForge development runs and GameTests only (`modLocalRuntime`); never compiled against or published |
| Twilight Forest | `curse.maven:the-twilight-forest-227639:7797302` (Twilight Forest 4.8.3345 for NeoForge 1.21.1; `twilight_version`) | NeoForge development runs and GameTests only (`modLocalRuntime`); never compiled against or published |
| NightConfig | `com.electronwill.night-config:{core,toml}:3.8.3` (`nightconfig_version`) | Fabric TOML parser, nested in its production JAR |

## Artifact and runtime version declarations

| Subject | Declaration |
| --- | --- |
| Some Googly Eyes artifact | `mod_version` in `gradle.properties` (`0.8.3`) |
| GeckoLib | optional on every loader; `4.7.4` or newer when present |
| Heads | optional on NeoForge, any version (`neoforge.mods.toml`); never required |
| Twilight Forest | optional on NeoForge, any version (`neoforge.mods.toml`); never required |
