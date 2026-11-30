# Mod review decisions

This mod's accepted behavior and settled review decisions. The shared review policy is in `code-review-decisions.md`; a specific decision here overrides a general one there.

API names, implementation observations, follow-up work, and verification claims below come from the 1.20.1 review unless explicitly scoped otherwise.

## Review scope

- A theoretical nested rendering call or a variant roll changed to an exact endpoint through /data is not an actionable defect without a realistic consequence.

## Development and build

- Keep `pack.mcmeta` in common. Each Forge-family module copies it into its own resources and de-duplicates it in `shadowJar`, so no loader module carries a hand-maintained copy. Do not propose moving it into the loader modules.
- Keep optional lightning-conversion injections in their existing shared Mixin; splitting them solely to make every injection required is unnecessary.

## Organization and naming

- Do not require a resolver rewrite or a merger of picker services solely to reduce file count.
- Keep independently owned client and server definition stores. Shared lookup and selection rules do not require shared mutable storage or merging client-only resolved-view caches with server state.
- The `HeadInfo` "helper" terminology and the `AppearanceOverride` "properties" terminology are deferred to one scripted cross-checkout rename. Do not perform either rename in 1.20.1 alone. Rename only the relevant domain identifiers; vanilla `Item.Properties` is unrelated.

## Commands and player experience

- The one command root is /sg.
- Visual authoring and /sg admin commands may require a player looking at the target. Selectors, server-console use, command blocks, and datapack execution are not requirements for these visual tools.
- Held-eye hurt/heal reactions should be visible to every viewer. The existing held-eye grow trigger on any damage is intentional; it need not match mobs' player-caused-damage gate.
- Preserve the existing protection policy for eye interactions with players; do not invent an additional attack-event/PvP-claim policy.
- `/sg spawn` keeps its own failure messages when a mob's creation or spawn finalization throws. Do not remove those catches in favor of vanilla's generic command-failure report.

## Rendering and integration

- The current aim-wink side is correct. Do not raise it again from an assumed model-axis convention.
- A single GeckoLib frame field is acceptable without a demonstrated nested-draw case.
- The held/item iris scale is a fixed choice for its appearance in the hand, independent of the mob-eye default. Equal values do not imply a shared tuning rule.
- Preserve working GUI item sizing and pause-independent GUI animation. An untested claim about a model transform is not a reason to rewrite rendering.
- Keep Twilight Forest, Heads, Citadel, and related optional integration support in common where it shares the existing pipeline, even if only Forge can use it in this checkout.
- Keep GeckoLib null-name checks.
- A model failure must leave other models a chance to succeed. Scope recoverable reflection failures to the affected model or attachment; family-wide unavailability is appropriate only when the shared API itself cannot load.
- Preserve the subclass-first positional attachment ordering used by `ChildMapResolver`. The contrary superclass-first description was a documentation error; changing traversal to match it would change saved attachment identities.

## Data and networking

- Preserve the working bundled eye-definition labels and placements, including entries whose labels name another Minecraft version. Do not retag, re-export, or delete them based only on the label.
- Preserve nearest-version fallback selection. This is intentional functionality, not obsolete compatibility.
- Keep the working Fabric persistent-data representation. A typed-attachment rewrite is not requested.
- Preserve saved keys and supported numeric color input forms. A reader accepting more in-range numeric types than its writer emits does not itself prove legacy support or a defect.
- Empty structure in an eye definition is an authoring error. A head with an empty `eyes` list or a variant with an empty `heads` list makes the reload reject that definition with a logged error, and the picker export refuses to write it. Neither path prunes it quietly.
- Head and self shearing may remove eyes and wear shears even if current definitions provide no eye to drop.
- Keep the shared vanilla CopyNbtFunction operation for placed-head loot on both loaders. Move shears-on-kill eye drops into the normal loot pipeline, so loot tables, loot modifiers, and the mob-loot game rule govern them. Accept that a pack which replaces or empties a mob's loot table can lose the eye drop. This is the chosen direction, not a claim that it is complete.
- Keep the shared packet-size reserve, including the extra framing byte on Fabric. A separate loader-specific limit is unnecessary.
- Preserve the present requirement that both endpoints have the mod while multiplayer behavior is verified. Dedicated-server multiplayer testing has not yet happened; Fabric's JOIN-time channel check is unverified, not a proven bug.
- Keep explicit stable numeric behavior wire IDs. A protocol bump or a difference between packet representations is not a reason to replace them with enum ordinals.
- Keep the shared version-range parser's established data-format semantics, including exact bare-version matching and nearest-version fallback. A loader-specific version API is not a replacement unless it preserves those semantics on every loader.

## Tests and logging

- Leave eyedMobDropsAnEyedHead, its TODO, and its commented-out loader wrappers unchanged and disabled. Investigating or reviving this test is deferred.
- Ignore the out-of-range-color manual reproduction issue; do not spend review effort rewriting that test.
- Keep Fabric protection-ordering checks manual; do not add permanent flag-gated refusal listeners.
- Startup logs should report whether optional Twilight Forest Mixins applied, without making the integration required.
- Effective server-config summaries should include behavior master switches.

## Evidence and remaining work

The individual reports retain implementation follow-up and explicitly unverified checks: released Forge 0.8.2 saved-data shape, Forge mooshroom conversion-event coverage, native block-entity persistence equivalence, and Fabric multiplayer channel timing. The unanswered Correctness question about client-level unload remains in that report.

The proposed removal of the placed-head spawn-protection check and the proposed Fabric interaction-advancement compensation remain unverified. Preserve the working paths until permitted evidence or the prepared runtime checks establish the upstream guarantee or missing credit. Successful builds do not settle either claim.
