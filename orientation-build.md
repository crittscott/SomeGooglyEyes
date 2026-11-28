<!-- FIXED HEADER: not content. Do not edit, trim, or count toward the size limit. -->
> **Orientation snapshot, not a specification.** Describes the code as it currently is; the code wins on any disagreement. See CLAUDE.md § Orientation files.
<!-- END FIXED HEADER -->

# Some Googly Eyes — build orientation

`build-env/` mirrors the inputs below at their active relative paths; Gradle reads the active files. Keep it synchronized. Orientation copies contain only fixed headers and headings. Exclude caches, generated output, IDE/run state, dependencies, mod sources/resources, GameTest sources, manifests, and release notes; the wrapper JAR is the sole binary.

## Snapshot contents

| Kind | Active paths |
| --- | --- |
| Gradle build | `settings.gradle`, `build.gradle`, `gradle.properties`, `gradle/code-analysis.gradle`, `common/build.gradle`, `fabric/build.gradle`, `fabric/gradle.properties`, `forge/build.gradle`, `forge/gradle.properties`, `neoforge/build.gradle`, `neoforge/gradle.properties` |
| Analysis rules | `config/pmd/trial.xml` |
| Gradle wrapper | `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.properties`, `gradle/wrapper/gradle-wrapper.jar` |
| Shared agent instructions | `CLAUDE.md`, `AGENTS.md`, `code-review.md`, `code-conventions.md`, `code-review-decisions.md`, `change-workflow.md` |
| Platform facts | `platform-notes.md` from this checkout |
| Build runner | `change.ps1`, `gradlews.ps1`, `tools/validation.ps1`, `tests/validation-runner.tests.ps1`, `.claude/skills/change/SKILL.md`, `runner-guide.md`, `.copier-answers.yml` |
| Git settings | `.gitignore`, `.gitattributes` |
| Orientation outlines | `orientation-player.md`, `orientation-code.md`, `orientation-build.md` |

## Build shape

The Groovy-DSL build has `common` plus the loaders in `enabled_platforms` (`fabric`, `forge`, `neoforge`). Root applies Architectury Loom/Architectury, mappings, and Java settings to subprojects. Loaders Shadow-bundle transformed common output, then remap production JARs. There is no Maven publication or stable public API. Architectury supplies `@ExpectPlatform` and its transformation at build time; Architectury API is not required at runtime.

`common` depends on Fabric Loader only for the `@Environment` annotation types the common Minecraft jar references and the Mixin annotations its common Mixins use. It also compiles the GeckoLib render integration against the compile-only `geckolib-common` artifact from GeckoLib's Cloudsmith Maven, and each loader module compiles its GeckoLib render-layer listener against that loader's own artifact; every GeckoLib `modCompileOnly` line is non-transitive. GeckoLib is optional at runtime, loaded in development runs, and not bundled. Architectury's injected annotations supply `@ExpectPlatform`.

`common` declares the access widener `common/src/main/resources/somegoogly.accesswidener` through `loom.accessWidenerPath`; every loader points its own `loom.accessWidenerPath` at common's. Forge and NeoForge read access transformers rather than wideners. Forge sets `convertAccessWideners` and names that widener in `extraAccessWideners` inside `loom.forge`; NeoForge names it in `remapJar`'s `atAccessWideners`. Either way remapping writes the converted rules into the production JAR.

Fabric Loom uses the legacy Mixin annotation processor and writes the fixed `somegoogly.refmap.json` refmap named by `somegoogly-fabric.mixins.json`; Fabric's `loom.mods` entry also lists common's source set. `common` uses the same processor for `somegoogly-common.mixins.json` and writes `somegoogly-common.refmap.json` for it, which Fabric needs because it resolves common Mixins against intermediary names. Forge registers the common config through `loom.forge.mixinConfig`; NeoForge registers it and the optional `somegoogly-twilight.mixins.json` through metadata; both run on Mojang names, so their `shadowJar` excludes the common refmap and their dev runs set `mixin.env.disableRefMap`.

Each loader module compiles against common through the `common` configuration. Fabric also places it on its runtime and development classpaths; Forge and NeoForge runs receive common only through their `developmentForge`/`developmentNeoForge` configurations, which Architectury's runtime transformer rewrites for `@ExpectPlatform`, and not through `loom.mods`, because a second, untransformed copy would split its packages across two modules. Fabric, Forge, and NeoForge each call the root `configureGameTests` helper, which creates a `gametest` source set over the shared assertions and structure fixture under `common/src/gametest` and registers `gametestJavadoc`; each loader adds its own wrappers and the `somegoogly_gametest` development mod's metadata, and wires that source set into a `runGameTestServer` run. Every loader clears its development GameTest world before a GameTest server run, and Fabric writes a JUnit-style report to `fabric/build/gametest-report.xml`. Loader metadata is expanded from the root `sharedModProperties` map plus each loader's version ranges.

On Windows, use `gradlew.bat`; `gradlew` is the POSIX launcher. The wrapper selects Gradle; the machine's Java configuration selects its host JVM, which (IntelliJ's Gradle JVM included) must be Java 21 or newer for google-java-format. The Java 21 toolchain from `java_version` controls compilation, Javadoc, and Gradle-launched Java executions, and sets Fabric's minimum Java; checker modes override only the compiler. Sources and Javadoc use UTF-8. Every module produces a sources JAR; each enabled loader includes common's main sources before remapping.

Each subproject has a production `javadoc` task. Each loader's `gametestJavadoc` includes the shared package-private GameTest assertions. Root `generateDocs` derives loaders from `enabled_platforms` and synchronizes these tasks' HTML into committed `docs/javadoc/<module>/` and `docs/javadoc/<loader>-gametest/` trees, separating overlapping class names. `docs/index.html` is the hand-maintained landing page; `docs/.nojekyll` makes GitHub Pages serve generated files unchanged. Generated docs are not build inputs, are excluded from `build-env/`, and have no Javadoc JARs.

The root `collectJars` task copies each enabled loader's existing production jar (`build/libs/<archivesName>-<version>.jar`) to the shared `../jars` for local launchers; it builds nothing, skips missing jars, overwrites same-named ones, and keeps other versions. `gradlews.ps1` runs `clean build`, `runGameTestServer`, `generateDocs`, and `collectJars` in sequence and reports each step's exit code. The root `cleanDev` task empties every module's `build/` and `run/` without removing the directories, and every `clean` empties `build/` rather than removing it, so the Dropbox ignore marks that `../dropbox-ignore.ps1` puts on those directories survive.

Forge/NeoForge owns its native loot declarations. Native `processResources` copies common's version-specific `pack.mcmeta` into the development resource root; `shadowJar` excludes duplicates only for that metadata. Fabric uses `implementation` plus Loom `include` for NightConfig core and TOML, so development and production both have the parser. Both `pack.mcmeta` files take their formats from `gradle.properties` through `processResources` expansion. The Mixin configs' Java level is expanded the same way: `mixin_java_version` for common's and the Forge-family configs, `java_version` for Fabric's.

The root project applies Spotless to every Java source set under `common`, `fabric`, `forge`, and `neoforge`. `spotlessApply` formats code and javadoc with google-java-format in AOSP style, reorders imports, trims trailing whitespace, and ends files with a newline; `// spotless:off` / `// spotless:on` keep the `/sg` Brigadier trees in their hand layout. `spotlessCheck` is not attached to `check`, so formatting never fails a build.

Analysis covers all source sets. `-Pquality=compiler` adds javac lint, `-Pquality=errorprone` adds Error Prone, and `-Pquality=nullaway` also adds NullAway, which checks `com.github.crittscott.somegoogly` against the source's `@Nullable` annotations with `CheckContracts`. Checker modes compile with JDK 21 and `--release 21`, keep Mixin processing, mark tests as test code, and cap output at `errorprone_max_warnings`; findings never fail the build, checker tools are not bundled, and unknown modes fail configuration. Root `analysisReview` runs advisory `pmdReview` (a Gradle `Pmd` task per source set under `config/pmd/trial.xml`, on Java 21, reporting to `build/reports/pmd/<module>/<sourceSet>.*`) and `cpdReview` (exact and approximate duplication at `cpd_minimum_tokens`, production separate from tests, reporting to `build/reports/cpd/`) from `gradle/code-analysis.gradle`, outside `check` and `build`.

The staged runner `change.ps1`, its `tools/validation.ps1` and fixture suite, `change-workflow.md`, `runner-guide.md`, and the `/change` skill come from the modkit template named in `.copier-answers.yml`; change them there. `gradlews.ps1` is the owner's plain build. The runner records each change in ignored `.validation/`: Begin (scope, ownership, diagnostic baseline), Format (Spotless and comment reflow), Ready (binds the review), Analyze (`build compileGametestJava`, then `analysisReview`, listing new diagnostics), Assess, and Finish (GameTests, docs, jars), all in NullAway mode with full logs on disk. Edits invalidate review and verification; retries need reasons.

## Exact build versions

| Component | Exact version or coordinate | Build role |
| --- | --- | --- |
| Gradle | `9.5.1` (`gradle-9.5.1-bin.zip`) | Wrapper-selected build engine |
| Architectury Loom | `1.17.493` | Minecraft development, mappings, runs, transforms, and remapping |
| Architectury Gradle plugin | `3.5.170` | Common/Fabric/Forge/NeoForge project organization and `@ExpectPlatform` |
| GradleUp Shadow plugin | `9.4.3` | Bundles transformed common output into loader JARs |
| Spotless Gradle plugin | `8.12.0` | Runs the source formatter |
| Error Prone Gradle plugin | `5.2.0` | Optional compiler integration |
| Error Prone core and annotations | `2.53.0` | Default analysis checks and compile-only library contracts |
| NullAway | `0.14.4` | Optional nullability checker on the processor path |
| PMD and CPD | `7.24.0` | Advisory analysis tools; CPD starts at `100` tokens |
| Error Prone compiler level | `21`, `--release 21` | Analysis compilation only |
| google-java-format | `2.0.0`, AOSP style | Java source and javadoc formatting; runs in the Gradle host JVM |
| Java toolchain level | `21` | Compilation, Javadoc, and Java execution |
| Minecraft | `1.21.1` | Compile and runtime target |
| Mojang mappings | Official mappings for `1.21.1` | Base mapping layer; no separate mapping version is declared |
| Parchment mappings | `org.parchmentmc.data:parchment-1.21.1:2024.11.17@zip` | Layer over the official mappings |
| Forge | `net.minecraftforge:forge:1.21.1-52.1.2` | Exact Forge compile and development-run baseline |
| NeoForge | `net.neoforged:neoforge:21.1.249` | Exact NeoForge compile and development-run baseline |
| Fabric Loader | `net.fabricmc:fabric-loader:0.16.14` | Fabric loader dependency |
| Fabric API | `net.fabricmc.fabric-api:fabric-api:0.102.1+1.21.1` | Fabric runtime and development API |
| GeckoLib | `software.bernie.geckolib:geckolib-{common,fabric,forge,neoforge}-1.21.1:4.7.4` | Compile-only optional render integration in common and each loader; development runs also load the loader artifacts (`modLocalRuntime`), plus `mixinextras-forge` (`localRuntime`) for GeckoLib's Mixins on Forge, never published |
| Heads | `maven.modrinth:heads:ujWQDDXJ` (Heads 2.1.1 for NeoForge 1.21.1) | NeoForge development runs and GameTests only (`modLocalRuntime`); never compiled against or published |
| Twilight Forest | `curse.maven:the-twilight-forest-227639:7797302` (Twilight Forest 4.8.3345 for NeoForge 1.21.1) | NeoForge development runs and GameTests only (`modLocalRuntime`); never compiled against or published |
| NightConfig | `com.electronwill.night-config:{core,toml}:3.8.3` (`nightconfig_version`) | Fabric TOML parser, nested in its production JAR |
| MixinExtras | `io.github.llamalad7:mixinextras-forge:0.4.1` | Forge development runs and GameTests only (`localRuntime`), for GeckoLib; never bundled |
| JSR 305 annotations | `com.google.code.findbugs:jsr305:3.0.2` | Compile-only nullability annotations, declared once for every module because Loom does not expose Minecraft's copy to common |

Java is pinned by major level only, without a vendor or patch version; the host JVM is unpinned. Core plugins use the wrapper Gradle version.

## Artifact and runtime version declarations

These versioned resource-expansion inputs describe produced artifacts.

Each loader expands its metadata (`fabric.mod.json`, `META-INF/mods.toml`, `META-INF/neoforge.mods.toml`) from the root `sharedModProperties`, which include `mod_homepage` and the source (`<homepage>/tree/<minecraft_version>`) and issue-tracker (`<homepage>/issues`) URLs derived from it.

| Subject | Declaration |
| --- | --- |
| Some Googly Eyes artifact | `0.8.3` |
| Fabric, Forge, and NeoForge GameTest support mods | `0.8.3` |
| Minecraft compatibility | exactly `1.21.1`; Forge and NeoForge syntax `[1.21.1]`, Fabric syntax `=1.21.1` |
| Forge compatibility | `[52.1.2,53)` |
| Forge JavaFML loader compatibility | `[52,53)` |
| NeoForge compatibility | `[21.1.249,21.2)` |
| NeoForge JavaFML loader compatibility | `[1,)` |
| Fabric Loader compatibility | `>=0.16.14` |
| Fabric Java compatibility | `>=21` |
| Fabric API runtime declaration | `>=0.102.1+1.21.1`; compilation uses `0.102.1+1.21.1` |
| GeckoLib | optional on every loader; `4.7.4` or newer when present |
| Heads | optional on NeoForge, any version (`neoforge.mods.toml`); never required |
| Twilight Forest | optional on NeoForge, any version (`neoforge.mods.toml`); never required |

## Resolution and version authorities

`gradle.properties` is the authority for the Minecraft, mapping, loader, API, compatibility, integration, and mod versions. It also holds the Java toolchain level, the Error Prone, NullAway, and PMD versions, the checker compiler level, the analysis warning cap, the CPD token threshold, and the JSR 305, google-java-format, and external Gradle plugin versions; `settings.gradle` applies the plugin versions through `pluginManagement`. The root `build.gradle` derives the Minecraft, Forge, and NeoForge metadata ranges from the exact versions, and `gradle/wrapper/gradle-wrapper.properties` pins Gradle itself. The loader scripts consume the root properties rather than restating dependency versions.

Plugin resolution uses Fabric Maven, Architectury Maven, Forge Maven, and the Gradle Plugin Portal. Every module declares Maven Central, Parchment Maven, and GeckoLib's Cloudsmith Maven, and the NeoForge module also declares NeoForge Maven and, exclusively for the `maven.modrinth` group, Modrinth Maven, and for the `curse.maven` group, CurseMaven; Loom supplies its standard Minecraft repositories. There is no Gradle version catalog, dependency-lock state, dependency-verification metadata, exact JDK distribution, or wrapper-distribution checksum in the repository.
