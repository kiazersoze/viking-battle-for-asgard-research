# Viking PC reverse-engineering coverage

This is a baseline for the installed Steam PC build. Each checklist item has equal weight. The score measures evidence against these scopes. It does not measure the fraction of executable instructions understood or the time remaining.

**Baseline on 5 December 2026** — 27 out of 72 points, or **37.5%**. There are 3 scopes without verified findings, 15 with verified components, 6 with representative paths traced, and 0 fully verified across their defined scope.

**Evidence review on 5 December 2026** — 36 out of 72 points, or **50%**. Eight scopes advanced from 1 to 2 when reviewed against their documented representative paths. Platform services advanced from 0 to 1 following verification of Steam import call sites. The score includes static traces and asset previews, and leaves game-wide behavior and variants open.

**Current score** — 48 out of 72 points, or **66.7%**. Startup, scheduling, Steam platform services, and campaign progression each advanced by one point after tracing representative paths.

## Scoring

| Score | Evidence required |
| ---: | --- |
| 0 | No verified finding for the scope |
| 1 | A format, component, or behavior is verified |
| 2 | A representative path is traced from its entry to an observable result, with gaps elsewhere in the scope |
| 3 | The defined scope is documented end to end, including variants and relevant failure or exit paths, with reproducible verification |

## Checklist

| Scope | Score | Evidence and remaining work |
| --- | ---: | --- |
| Engine startup and shutdown | 2 | Normal PC branch traced from runtime entry through initialization, frame loop, and teardown. Alternate paths remain open. [Evidence](pc-engine-lifecycle.md) |
| File and archive loading | 2 | All five PAK2 and four facial MPAK directories validated. Text BIN decoding and a PAK2 lookup path verified. Other archive formats and fallback paths remain open. [Evidence](pak2-character-archives.md) |
| Scheduler and frame loop | 2 | All 89 PC tasks mapped. One scheduler path is traced from tick setup through callback invocation and dependent release. Alternate configuration and manual dispatch remain open. [Evidence](pc-task-registration.md#runtime-dispatch-and-completion) |
| Level loading and entity dispatch | 2 | Entity layout and dispatch, 819 spawn groups, and 57,498 exported event links. Further tags and runtime lifecycles remain open. |
| World geometry and streaming | 2 | A world-space segment query is traced from endpoint cell conversion through bounds filtering, plane tests, and the returned hit. Terrain loading and streaming remain open. [Evidence](world-collision-query.md) |
| Navigation and path data | 2 | Gorge tag-173 points traced through spline loading, cumulative distance and patrol completion. World navigation and pathfinding remain open. [Evidence](gorge-squad-09.md#patrol-routes-and-completion) |
| Campaign progression | 2 | Camp Gorge clear traced through saved flag update, restore support, and the completed/incomplete branch on re-entry. Full progression across all three maps remains open. [Evidence](campaign-progress.md#camp-gorge-completion-state) |
| Quests and objectives | 2 | Gorge readiness and champion-related paths traced. Remaining campaign quest trees remain open. |
| Battle staging and victory | 2 | Gorge start, waves, and victory counters traced. Other battle stages and outcomes remain open. |
| Character spawning and binding | 2 | Spawn group inputs and live character resource binding traced. Other spawn variants remain open. |
| Squad behavior and tactics | 2 | Wave activation traced through squad startup and dispatch of the configured first patrol, whose completion queues draw-weapon. Squad-specific target selection and first attack remain open. [Evidence](gorge-squad-09.md) |
| Individual AI | 2 | A target-selection path is traced from candidate registration through filtering and distance comparison to the controller target write. The gameplay events using it remain open. [Evidence](gorge-squad-09.md#candidate-selection) |
| Combat and enemy encounters | 2 | One hit event is traced from attack damage calculation through health update and death dispatch. Other combat variants remain open. [Evidence](attack-damage.md#hit-event-to-health-update) |
| Items, pickups, and inventory | 2 | Battle Horn award-to-inventory and health pickup paths traced. Other item lifecycles remain open. |
| PC controls | 2 | Xbox 360 B traced from DirectInput input state to the matched-combat climb-on check. Other command bindings and input variants remain open. |
| Camera | 2 | Follow-camera preset traced through camera construction and per-frame position output. Full mode and obstruction behavior remains open. |
| UI and localization | 2 | Main-menu script branches and localized labels traced from the saved progress value to Continue availability and New Game+ labeling. Full menus and HUD behavior remain open. [Evidence](campaign-progress.md) |
| Saves and checkpoints | 2 | Options traced from capture and file I/O through restore to applied music and volume gain. Full campaign and checkpoint restoration remain open. [Evidence](autosave-options.md#save-and-restore-path) |
| Character models and skeletons | 2 | Skarin packed vertices, weights and hierarchy traced into an assembled body mesh in Blender. Accessory bone poses and other model families remain open. |
| Character animation | 2 | Front-end standing clip traced from the bank directory through all 21 source poses to a frame-checked Blender loop. Other clip families and transitions remain open. |
| Rendering, materials, and effects | 2 | A decoded movie frame is traced through texture and material binding to the indexed draw. World render passes and effects remain open. [Evidence](pc-movie-playback.md#movie-frame-rendering) |
| Audio and music | 2 | Movie audio traced from DirectSound setup through streaming buffer refill and playback. Gameplay music and effects routing remain open. [Evidence](pc-movie-playback.md#audio-lifecycle) |
| Cutscenes and cinematics | 2 | PC movie player traced from indexed USM selection through decoder service, frame handoff, and cleanup. Skip input and scripted cutscene sequencing remain open. [Evidence](pc-movie-playback.md#movie-lifecycle) |
| Platform services and achievements | 2 | Steam initialization, callback registration and loop dispatch, and shutdown traced on the normal PC path. Achievement behavior remains open. [Evidence](pc-engine-lifecycle.md) |

Update the score when a scope meets the next evidence threshold.

## Steam platform calls

REA's PE import inventory identifies `SteamAPI_Init` at IAT slot `00696454`, `SteamAPI_RunCallbacks` at `00696460`, and `SteamAPI_Shutdown` at `00696464`. The Ghidra instruction listing confirms an indirect call to Init at `00427c61`, an import thunk for RunCallbacks at `004f4180`, and an indirect call to Shutdown at `0056057f`. The listing also identifies `004f51d0` loading the callback registration and unregistration imports. Runtime dispatch and achievement IDs remain open.

## PC audio output

REA's PE import inventory lists one import from `DSOUND.dll`, ordinal 11 at `00696020`. The installed 32-bit Windows DLL exports ordinal 11 as `DirectSoundCreate8`. Ghidra resolves the executable's import thunk at `0068c478` to two callers, `00413efe` and `0062d660`. Both setup routines create a window named `CriSmpSoundOutput` before initializing DirectSound, and return failure through a cleanup helper when setup fails. Their output setup constructs six-channel and eight-channel 16-bit PCM format blocks respectively, with a 44.1 kHz fallback. The caller conditions that choose these paths and the asset-to-playback path remain open.
