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

This checkout targets Minecraft 26.1.2. The Groovy-DSL build has `common` plus the loaders in `enabled_platforms` (`fabric`, `forge`, `neoforge`). Root applies Loom's `dev.architectury.loom-no-remap` plugin and Architectury to each subproject; Minecraft is unobfuscated, so nothing is mapped or remapped. Each loader Shadow-bundles transformed common output into its production JAR, which `assemble` includes; the loader-only JAR has the `dev` classifier, and loader sources JARs include common's sources. Architectury supplies `@ExpectPlatform` at build time only. No Maven publication is declared.

`common` compiles against Mixin (NeoForge's runtime release), Fabric Loader, and MixinExtras. GeckoLib is compile-only in common and every loader, using `com.geckolib:geckolib-<module>-26.1.2:5.5.2` from its Cloudsmith Maven, non-transitively. It is optional at runtime, loaded in development runs, and not bundled.

NeoForge development runs and GameTests load Heads 4.0.0 through `runtimeOnly`, pinned by the Modrinth version id in `heads_version` and resolved through an exclusive Modrinth Maven repository. Heads is optional and is never compiled against or bundled. Twilight Forest 4.9.3850 loads the same way, pinned by the CurseForge file id in `twilight_version` and resolved through an exclusive CurseMaven repository.

Fabric bundles NightConfig core and TOML as nested dependencies through Loom's `include` configuration; the parser is an implementation dependency during development. Every module declares Maven Central, which supplies these modules and the shared annotation dependency.

`common` declares `common/src/main/resources/somegoogly.accesswidener` in the `official` namespace through `loom.accessWidenerPath`, and every loader references it. Fabric injects the widener into its production Shadow JAR with `loom.injectAccessWidener`. Forge and NeoForge convert it on their Shadow tasks through `loom.getForge().convertAccessWideners` and `loom.getNeoForge().convertAccessWideners`. Development uses the declared widener directly.

The shared Mixin configs declare `JAVA_21` from `mixin_java_version`, which Forge's Mixin recognizes; Fabric's declares `JAVA_25` from `java_version`. All use unobfuscated Mojang names without refmaps or the legacy annotation processor. Forge registers the common and optional `somegoogly-iceandfire.mixins.json` configs via `loom.forge.mixinConfig`; NeoForge registers both plus optional `somegoogly-twilight.mixins.json` in metadata; Fabric lists common, Twilight Forest, and `somegoogly-fabric.mixins.json` in `fabric.mod.json`. MixinExtras supports context capture in item-model extraction and skull submission.

Forge and NeoForge copy common’s `pack.mcmeta` into their own processed resources so loader-owned data is recognized in development, retaining one copy in the production Shadow JAR. The combined pack declares `min_format` `[84, 0]` and `max_format` `[101, 1]`, encompassing client resource format 84 and data format 101.1 without legacy pack metadata. Shared GameTest fixtures declare `[101, 1]` for both limits. Picker exports derive both data-format numbers from the running game. Both `pack.mcmeta` files take their formats from `gradle.properties` through `processResources` expansion.

Each loader module compiles against common through the `common` configuration. Fabric also puts it on its runtime classpaths; Forge and NeoForge runs get common only through `developmentForge`/`developmentNeoForge`, which Architectury's runtime transformer rewrites for `@ExpectPlatform`, not through `loom.mods`, since a second untransformed copy would split its packages. Forge and NeoForge’s `runClient`, `runServer`, and `runGameTestServer` tasks depend on common’s `jar`, which also processes common resources before the runtime transformer loads that development JAR. Each loader calls the root `configureGameTests` helper, which creates a `gametest` source set over the shared assertions and structure fixture in `common/src/gametest` and registers `gametestJavadoc`; the loader adds its wrappers and the `somegoogly_gametest` metadata and wires the set into `runGameTestServer`. Fabric discovers its non-static annotated methods through `fabric-gametest` entrypoints; Forge registers 191 test functions and NeoForge registers 197 with `DeferredRegister` and load matching test-instance resources from their own GameTest resources. Each loader clears its GameTest world before each run; Fabric writes a JUnit-style report to `fabric/build/gametest-report.xml`. Loader metadata expands root `sharedModProperties` plus each loader's version ranges.

On Windows, use `gradlew.bat`; `gradlew` is the POSIX launcher. The wrapper selects Gradle; the machine's Java configuration selects its host JVM, which (IntelliJ's Gradle JVM included) must support Java 25. The Java 25 toolchain from `java_version` controls compilation, Javadoc, and Gradle-launched Java executions, and sets Fabric's minimum Java; checker modes override only the compiler. Sources and Javadoc use UTF-8. Every module produces a sources JAR; loader source archives include common's main sources.

Each subproject has a production `javadoc` task. Each loader's `gametestJavadoc` includes the shared package-private GameTest assertions. Root `generateDocs` derives loaders from `enabled_platforms` and synchronizes these tasks' HTML into committed `docs/javadoc/<module>/` and `docs/javadoc/<loader>-gametest/` trees, separating overlapping class names. `docs/index.html` is the hand-maintained landing page; `docs/.nojekyll` makes GitHub Pages serve generated files unchanged. Generated docs are not build inputs, are excluded from `build-env/`, and have no Javadoc JARs.

The root `collectJars` task copies each enabled loader's existing production jar (`build/libs/<archivesName>-<version>.jar`) to the shared `../jars` for local launchers; it builds nothing, skips missing jars, overwrites same-named ones, and keeps other versions. `gradlews.ps1` runs `clean build`, `runGameTestServer`, `generateDocs`, and `collectJars` in sequence and reports each step's exit code. The root `cleanDev` task empties every module's `build/` and `run/` without removing the directories, and every `clean` empties `build/` rather than removing it, so the Dropbox ignore marks that `../dropbox-ignore.ps1` puts on those directories survive.

The root project applies Spotless to every Java source set under `common`, `fabric`, `forge`, and `neoforge`. `spotlessApply` formats code and javadoc with google-java-format in AOSP style, reorders imports, trims trailing whitespace, and ends files with a newline; `// spotless:off` / `// spotless:on` keep the `/sg` Brigadier trees in their hand layout. `spotlessCheck` is not attached to `check`, so formatting never fails a build.

Analysis covers all source sets. `-Pquality=compiler` adds javac lint, `-Pquality=errorprone` adds Error Prone, and `-Pquality=nullaway` also adds NullAway, which checks `com.github.crittscott.somegoogly` against the source's `@Nullable` annotations with `CheckContracts`. Checker modes compile with JDK 25 and `--release 25`, mark tests as test code, and cap output at `errorprone_max_warnings`; findings never fail the build and unknown modes fail configuration. Root `analysisReview` runs advisory `pmdReview` (a Gradle `Pmd` task per source set under `config/pmd/trial.xml`, on Java 25, reporting to `build/reports/pmd/<module>/<sourceSet>.*`) and `cpdReview` (exact and approximate duplication at `cpd_minimum_tokens`, production separate from tests) from `gradle/code-analysis.gradle`, outside `check` and `build`.

The staged runner `change.ps1`, its `tools/validation.ps1` and fixture suite, `change-workflow.md`, `runner-guide.md`, and the `/change` skill come from the modkit template named in `.copier-answers.yml`; change them there. `gradlews.ps1` is the owner's plain build. The runner records each change in ignored `.validation/`: Begin (scope, ownership, diagnostic baseline), Format (Spotless and comment reflow), Ready (binds the review), Analyze (`build compileGametestJava`, then `analysisReview`, listing new diagnostics), Assess, and Finish (GameTests, docs, jars), all in NullAway mode with full logs on disk. Edits invalidate review and verification; retries need reasons.

## Exact build versions

| Component | Exact version or coordinate | Build role |
| --- | --- | --- |
| Gradle | `9.5.1` (`gradle-9.5.1-bin.zip`) | Wrapper-selected build engine |
| Architectury Loom | `1.17.493`, `dev.architectury.loom-no-remap` | Unobfuscated Minecraft development, runs, and transforms |
| Architectury Gradle plugin | `3.5.170` | Common/Fabric/Forge/NeoForge project organization and `@ExpectPlatform` |
| GradleUp Shadow plugin | `9.4.3` | Bundles transformed common output into loader JARs |
| Spotless Gradle plugin | `8.12.0` | Runs the source formatter |
| Error Prone Gradle plugin | `5.2.0` | Optional compiler integration |
| Error Prone core and annotations | `2.53.0` | Default analysis checks and compile-only library contracts |
| NullAway | `0.14.4` | Optional nullability checker on the processor path |
| PMD and CPD | `7.24.0` | Advisory analysis tools; CPD starts at `100` tokens |
| Error Prone compiler level | `25`, `--release 25` | Analysis compilation only |
| google-java-format | `2.0.0`, AOSP style | Java source and javadoc formatting; runs in the Gradle host JVM |
| Java toolchain level | `25` | Compilation, Javadoc, and Java execution |
| Minecraft | `26.1.2` | Compile and runtime target |
| Forge | `net.minecraftforge:forge:26.1.2-64.1.0` | Exact Forge compile and development-run baseline |
| NeoForge | `net.neoforged:neoforge:26.1.2.112` | Exact NeoForge compile and development-run baseline |
| Fabric Loader | `net.fabricmc:fabric-loader:0.19.3` | Fabric loader dependency |
| Fabric API | `net.fabricmc.fabric-api:fabric-api:0.155.3+26.1.2` | Fabric runtime and development API |
| GeckoLib | `com.geckolib:geckolib-{common,fabric,forge,neoforge}-26.1.2:5.5.2` | Compile-only optional render integration in common and every loader; development runs also load the loader artifacts (`runtimeOnly`), never published |
| Heads | `maven.modrinth:heads:BuDAyMnG` (Heads 4.0.0) | NeoForge development runs and GameTests only (`runtimeOnly`); never bundled |
| Twilight Forest | `curse.maven:the-twilight-forest-227639:9417882` (Twilight Forest 4.9.3850) | NeoForge development runs and GameTests only (`runtimeOnly`); never bundled |
| NightConfig | `com.electronwill.night-config:{core,toml}:3.8.3` | Bundled Fabric TOML parser |
| Mixin | `net.fabricmc:sponge-mixin:0.17.3+mixin.0.8.7` | Common's compile-only Mixin annotations, substituted to match NeoForge's runtime |
| MixinExtras | `io.github.llamalad7:mixinextras-common:0.5.3` | Compile-only context and operation injection API; loaders provide runtime support |
| JSpecify annotations | `org.jspecify:jspecify:1.0.0` | Compile-only nullability annotations, declared once for every module |

The Java setting is exact only at the language/toolchain-major level. The repository pins no JDK vendor, distribution, patch release, or host JVM for Gradle. Gradle core plugins use Gradle `9.5.1` and have no separate declared version.

## Artifact and runtime version declarations

Resource expansion consumes these artifact and runtime versions.

Each loader expands its metadata (`fabric.mod.json`, `META-INF/mods.toml`, `META-INF/neoforge.mods.toml`) from the root `sharedModProperties`, which include `mod_homepage` and the source (`<homepage>/tree/<minecraft_version>`) and issue-tracker (`<homepage>/issues`) URLs derived from it.

| Subject | Declaration |
| --- | --- |
| Some Googly Eyes artifact | `0.8.3` |
| Fabric, Forge, and NeoForge GameTest support mods | `0.8.3` |
| Minecraft compatibility | exactly `26.1.2`; Forge and NeoForge syntax `[26.1.2]`, Fabric syntax `=26.1.2` |
| Forge compatibility | `[64.1.0,65)` |
| Forge JavaFML loader compatibility | `[64,65)` |
| NeoForge compatibility | `[26.1.2.112,26.1.3)` |
| NeoForge JavaFML loader compatibility | `[1,)` |
| Fabric Loader compatibility | `>=0.19.3` |
| Fabric Java compatibility | `>=25` |
| Fabric API runtime declaration | `>=0.155.3+26.1.2`; compilation uses `0.155.3+26.1.2` |
| GeckoLib | metadata permits optional `5.5.2` or newer on every loader |

## Resolution and version authorities

`gradle.properties` owns the Minecraft, mapping, loader, API, compatibility, integration, configuration-library, and mod versions; the Java toolchain level; the Error Prone, NullAway, and PMD versions, checker compiler level, analysis warning cap, and CPD token threshold; and the JSpecify, google-java-format, and external Gradle plugin versions, which `settings.gradle` applies through `pluginManagement`. Root `build.gradle` derives the Minecraft, Forge, and NeoForge metadata ranges; `gradle/wrapper/gradle-wrapper.properties` pins Gradle. Loader scripts consume the root properties.

Plugin resolution uses Fabric Maven, Architectury Maven, Forge Maven, and the Gradle Plugin Portal. Every module declares Maven Central and GeckoLib’s Cloudsmith Maven, and the NeoForge module also declares NeoForge Maven, an exclusive Modrinth Maven repository for `maven.modrinth`, and an exclusive CurseMaven repository for `curse.maven`; Loom supplies its standard Minecraft repositories. There is no Gradle version catalog, dependency-lock state, dependency-verification metadata, exact JDK distribution, or wrapper-distribution checksum in the repository.
