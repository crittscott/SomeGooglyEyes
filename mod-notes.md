# Some Googly Eyes notes

What `CLAUDE.md` leaves to this mod: its interface, its exceptions to the shared principles, and its release documents. Where this file is more specific than `CLAUDE.md`, it governs.

## Interface

- There is one command root, /sg; visual authoring may require a player looking at the target. Keep the routing needed for this interface.

## Exceptions to the principles

- Code fits its target: the accepted bundled eye definitions in mod-review-decisions.md are an explicit exception; preserve their working version labels and nearest-version fallback.
- Recoverable optional-integration failures are isolated to the affected model or attachment so other models can succeed.

## Release documents

- `docs/curseforge-description.md` describes only this checkout's Minecraft version and links absolutely to this version's branch; `docs/curseforge-description.html` is its HTML rendering. Change them together.
