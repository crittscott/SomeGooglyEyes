<!-- FIXED HEADER: not content. Do not edit, trim, or count toward the size limit. -->
> **Orientation snapshot, not a specification.** Describes the code as it currently is; the code wins on any disagreement. See CLAUDE.md § Orientation files.
<!-- END FIXED HEADER -->

# Some Googly Eyes — build orientation

`build-guide.md` describes the shared build modkit manages. This file describes only what Some Googly Eyes adds to it: the mod's own `mod.gradle` files and the versions in `gradle.properties`.

## Mod additions

The root `mod.gradle` adds `geckolib_version` to `sharedModProperties`, so loader metadata declares the GeckoLib version the optional integration was built against, and gives every subproject GeckoLib's Cloudsmith Maven (`https://dl.cloudsmith.io/public/geckolib3/geckolib/maven/`).

GeckoLib is the optional render integration. It is compile-only everywhere, non-transitive, and never bundled. `common` compiles the integration against the `geckolib-common` artifact (`modCompileOnly`); each loader compiles its render-layer listener against its own artifact and also loads it in development runs (`modLocalRuntime`), so the integration's gate and listener run there. Non-transitive keeps GeckoLib's declared dependencies from raising the API versions the build compiles against or, on the Forge-family loaders, loading second copies of the game's libraries.

Fabric has no native config parser, so `fabric/mod.gradle` adds NightConfig core and TOML with `implementation` plus Loom `include`: development and production both have the parser, nested in the production JAR.

`neoforge/mod.gradle` declares Modrinth Maven (`https://api.modrinth.com/maven`), exclusively for the `maven.modrinth` group. Through it it loads Heads in NeoForge development runs and GameTests only (`modLocalRuntime`), so its heads can be checked; the mod never compiles against or publishes it.

## Mod dependency versions

| Component | Exact version or coordinate | Build role |
| --- | --- | --- |
| GeckoLib | `software.bernie.geckolib:geckolib-{common,fabric,forge,neoforge}-1.21.11:5.4.5` (`geckolib_minecraft`, `geckolib_version`) | Compile-only optional render integration in common and each loader; development runs also load the loader artifacts (`modLocalRuntime`), never published |
| Heads | `maven.modrinth:heads:6ZDftaxE` (Heads 3.1.0 for NeoForge 1.21.11; `heads_version`) | NeoForge development runs and GameTests only (`modLocalRuntime`); never compiled against or published |
| NightConfig | `com.electronwill.night-config:{core,toml}:3.8.3` (`nightconfig_version`) | Fabric TOML parser, nested in its production JAR |

## Artifact and runtime version declarations

| Subject | Declaration |
| --- | --- |
| Some Googly Eyes artifact | `mod_version` in `gradle.properties` (`0.8.3`) |
| GeckoLib | optional on every loader; `5.4.5` or newer when present |
| Heads | optional on NeoForge, any version (`neoforge.mods.toml`); never required |
