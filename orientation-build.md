<!-- FIXED HEADER: not content. Do not edit, trim, or count toward the size limit. -->
> **Orientation snapshot, not a specification.** Describes the code as it currently is; the code wins on any disagreement. See CLAUDE.md § Orientation files.
<!-- END FIXED HEADER -->

# Some Googly Eyes — build orientation

`build-guide.md` describes the shared build modkit manages. This file describes only what Some Googly Eyes adds to it: the mod's own `mod.gradle` files and the versions in `gradle.properties`.

## Mod additions

The root `mod.gradle` adds `geckolib_version` to `sharedModProperties`, so loader metadata declares the GeckoLib version the optional integration was built against, and gives every subproject GeckoLib's Cloudsmith Maven (`https://dl.cloudsmith.io/public/geckolib3/geckolib/maven/`).

GeckoLib is the optional render integration. It is compile-only everywhere, non-transitive, and never bundled. `common` compiles the integration against the `geckolib-common` artifact (`compileOnly`); Fabric and NeoForge each compile their render-layer listener against their own artifact and also load it in development runs (`runtimeOnly`), so the integration's gate and listener run there. Non-transitive keeps GeckoLib's declared dependencies from raising the API versions the build compiles against or, on the Forge-family loaders, loading second copies of the game's libraries. The Forge module has no GeckoLib integration on this version. GeckoLib has no exact-26.1.1 release, so the build uses the 26.1 artifacts; runtime compatibility on 26.1.1 is unverified.

Fabric has no native config parser, so `fabric/mod.gradle` adds NightConfig core and TOML with `implementation` plus Loom `include`: development and production both have the parser, nested in the production JAR.

## Mod dependency versions

| Component | Exact version or coordinate | Build role |
| --- | --- | --- |
| GeckoLib | `com.geckolib:geckolib-{common,fabric,neoforge}-26.1:5.5` (`geckolib_minecraft`, `geckolib_version`) | Compile-only optional render integration in common, Fabric and NeoForge; development runs also load the loader artifacts (`runtimeOnly`), never published |
| NightConfig | `com.electronwill.night-config:{core,toml}:3.8.3` (`nightconfig_version`) | Fabric TOML parser, nested in its production JAR |

## Artifact and runtime version declarations

| Subject | Declaration |
| --- | --- |
| Some Googly Eyes artifact | `mod_version` in `gradle.properties` (`0.8.3`) |
| GeckoLib | metadata permits optional `5.5` or newer on Fabric and NeoForge; runtime compatibility on 26.1.1 is unverified |
