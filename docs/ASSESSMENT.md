# MC Baseball: revival assessment (2026-12-17)

MC Baseball is back in active development at Halfspace. This is what exists, measured rather than assumed. Live development plan: [BACKLOG.md](BACKLOG.md).

## Build and launch reliability (measured)

Fresh checkout, Linux, JDK 21 with Gradle's Java 17 toolchain:

| Check | Result |
|---|---|
| `./gradlew build` | **BUILD SUCCESSFUL** in 3 m 37 s; `mcbaseball-0.11.0.jar` (845 KB) |
| Unit tests | **106 passed, 0 failed**, 1 skipped (the opt-in live MLB API smoke test) |
| `./gradlew runGameTestServer` | **All 21 required GameTests passed** (6 m 30 s cold, including asset download), including a full 9-inning NPC game |
| Compiler warnings | 7, all the same: `new ResourceLocation(String, String)` is deprecated for removal (renderers, network, sounds) |
| Server log during GameTests | 14 warnings: "Tried to load a block entity for block air" (stale block-entity data inside the test structures) |

**Not measured here:**
- a real client session (rendering, controls, feel);
- multiplayer with two real clients;
- frame rate.

All three need a person and a Minecraft client.

## What the game is

A playable game of baseball for **Minecraft Forge 1.20.1**:
- build a stadium (stadium kit, home plate, bases, pitcher's rubber, foul poles, field controller, scoreboard);
- mark the field;
- pick teams and play with humans and NPCs at four difficulty levels (Rookie, Normal, All-Star, Legend).

It includes pitching (six pitch types, aiming, timing meter), batting, fielding, base running, ball physics (drag, Magnus, surfaces, altitude), NPC players with animations, uniforms and jersey numbers, game and career stats, and a scoreboard and HUD.

**Live Mode** (phases 1–4 of 7) follows a real MLB game: a browser of today's games, a live scoreboard HUD, an exactly-once event queue, and NPCs replaying each real pitch and batted ball.

## Architecture and dependencies

| Item | |
|---|---|
| Platform | Minecraft 1.20.1, Forge 47.4.26, ForgeGradle 6, Java 17 (official mappings) |
| Size | about 190 main Java classes (26k lines incl. tests), 21 test classes, 3 GameTest classes |
| Packages | game (rules, phases, lineups), pitching, batting, fielding, physics, npc (+ AI), field, scoreboard, stats, team, network (SimpleChannel, protocol 5), client (screens, HUD, rendering), live (MLB data, session, recreation), config, command, gametest |
| External service | **MLB Stats API** (`statsapi.mlb.com`), server-side only, async, demand-driven polling, backoff. Clients never make requests. |
| Config | client, common and server `ForgeConfigSpec` files (physics tuning, throwing, live data) |
| Licence | `All Rights Reserved` (mod metadata) |

**Source history.** The 0.7.0 source was recovered from the released jar (decompile + remap); the rebuilt jar matches all 2,897 original signatures. Live Mode was added after that (0.11.0). The git history has 5 commits, all on 2026-10-03.

## Known defects and unfinished work

1. **Live Mode phases 5–7 are not built:**
   - basic outcomes shown in play;
   - runners and fielding detail (double plays, steals, errors, sacrifices, substitutions);
   - broadcast cameras, presentation and crowd.
2. Live watches don't survive a server restart. This is documented as a current limitation.
3. Pitch types: no cutter or splitter (mapped to the nearest existing type).
4. 7 uses of a constructor that later Minecraft versions remove. It only matters if the mod moves to a newer version.
5. Stale block-entity data in the GameTest structures (14 warnings per run).
6. Recovered (decompiled) code: names and comments in the pre-0.7.0 parts may be less descriptive than hand-written code.

## Original development objectives (from the repository)

A complete, playable baseball game in Minecraft. Live Mode's stated goal: "the real game decides every outcome; the mod's systems make it look right." Its roadmap ends with broadcast cameras, presentation and crowd.

## Opportunities

- **Presentation:** broadcast cameras, crowd, sound and announcer cues (Live Mode phase 7) would lift both normal and live games.
- **Onboarding:** an in-game guide for building a field (the field setup has several steps; Field Setup already shows FIELD READY).
- **Stats:** career stats exist; a season or league mode could reuse them.
- **Real-data safety:** keep MLB data server-side and respect the API's terms. Check them before any public release.
- **Platform:** staying on Forge 1.20.1 is cheapest now; moving to NeoForge 1.21.1 would align with the studio's other mods (see the shared-technology research in Halfspace's PinPoint repository). That's a decision for CJ.

## Decisions requiring CJ

1. Platform: stay on Forge 1.20.1 (recommended while reviving) or port to NeoForge 1.21.1 later.
2. Live Mode: finish phases 5–7 first, or improve normal gameplay and presentation first.
3. Before any public release: the MLB Stats API terms of use, and the use of real player names.
4. Rename the default branch (currently `claude/adoring-hopper-zwgpai`) to `main`. This is a repository setting.
