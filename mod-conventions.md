# Mod conventions

This mod's own code conventions: rules and examples that name its classes, features, or integrations. The shared rules are in `code-conventions.md`; where a rule here is more specific, it takes precedence.

## Adding a variant of something that exists

- Each new surface, mob family, or setting is the variant most likely to copy the last one; read its siblings first.

## Hooking the game

None yet.

## Guards and failures

- A recoverable model or attachment failure must not disable every model in its library family.

## Porting a change to another version

- The accepted bundled eye-definition labels and placements are an exception to removing what the target cannot use; do not remove or retag them solely to make the checkout look version-pure.

## Values and text

- The held/item iris scale is an independent fixed visual choice; do not make it track mob-eye defaults. Keep the shared conservative packet-framing reserve rather than splitting limits to recover one byte.

## Runtime state and scope

- A cache of bones belonging to one model instance must not return another instance's bones merely because the models compare equal.

## Networking

None yet.

## Commands

- Keep /sg as the only command root, with the client/server routing it needs.
- Visual authoring and admin commands may require a player looking at the target. Do not add selectors or server-console support merely for conventionality.

## Tests

- The disabled eyed-head test and manual Fabric protection-ordering checks are explicit exceptions in mod-review-decisions.md; leave them as they are.

## Organization

- The accepted Twilight Forest, Heads, and Citadel support may stay in common; it is not a placement defect.

## Formatting

- `// spotless:off` / `// spotless:on` keep the `/sg` Brigadier trees in their hand layout.

## Member ordering

- The identity class in common is `SomeGooglyCommon`; the Forge entry point whose constructor holds the registration and wiring statements is `SomeGooglyForge`.
- Deliberately grouped field blocks are used by e.g. `EyeBehavior.Instance`, `GooglyTracker`, and `PickerState`.
