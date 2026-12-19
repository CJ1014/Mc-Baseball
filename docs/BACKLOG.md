# MC Baseball development backlog

*Living document; continuous development (no milestones). Based on the measured [ASSESSMENT.md](ASSESSMENT.md).*

## Current objectives
1. Keep the build and all tests green while development resumes (baseline: 106 unit tests, 21 GameTests).
2. Decide the next focus with CJ: Live Mode phases 5–7, or normal-game presentation (see "Decisions").
3. A first human play session (single player and two-client multiplayer) to find what the automated tests can't.

## Active work
| Work | State |
|---|---|
| Revival assessment | done (this branch) |
| Build/test baseline | done: green |
| CI (build, 106 unit tests, 21 GameTests on every push and PR) | done |

## Known defects
- Stale block-entity data in the GameTest structures (14 warnings per run).
- Live watches are lost on server restart (documented limitation).

## Technical debt
- 7 deprecated-for-removal `ResourceLocation(String, String)` calls.
- Decompiled pre-0.7.0 code: improve names and comments where the work touches it, not in a big-bang rewrite.
- Default branch named `claude/adoring-hopper-zwgpai`; no `main`.

## Upcoming features (not gated)
- **Live Mode:** ~~basic outcomes in play~~ (done: `LiveOutcome`, base-path running, home-run trot) → runners, fielding detail and substitutions → broadcast cameras, presentation and crowd.
- Cutter and splitter pitch types.
- Field-building guide in game.
- Season or league mode on top of career stats.

## Dependencies
- Live Mode needs the MLB Stats API to be reachable from the server; recorded games cover development and tests.
- Any port to NeoForge 1.21.1 would come before shared-template or shared-component reuse with the studio's other mods.

## Testing and validation
- Every change: `./gradlew build` (unit tests) and `./gradlew runGameTestServer` (21 GameTests).
- Live Mode: recorded-game fixtures; `-Dmcbaseball.liveTests=true` for the real API, only when needed.
- **Still needed by a person:** client rendering and controls, two-client multiplayer, frame rate on CJ's laptop.

## Decided (2026-12-19)
- Stay on Forge 1.20.1 for now.
- Finish Live Mode (phases 5–7) before presentation work.

## Decisions requiring CJ
- MLB data and player names before any public release.
- Renaming the default branch to `main` (approved; it's a repository setting that can't be changed from the development environment).
