# Viking PC reverse-engineering coverage

This is a baseline for the installed Steam PC build. Each checklist item has equal weight. The score measures evidence against these scopes. It does not measure the fraction of executable instructions understood or the time remaining.

**Baseline on 5 December 2026** — 27 out of 72 points, or **37.5%**. There are 3 scopes without verified findings, 15 with verified components, 6 with representative paths traced, and 0 fully verified across their defined scope.

**Evidence review on 5 December 2026** — 36 out of 72 points, or **50%**. Eight scopes advanced from 1 to 2 when reviewed against their documented representative paths. Platform services advanced from 0 to 1 following verification of Steam import call sites. The score includes static traces and asset previews, and leaves game-wide behavior and variants open.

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
| Engine startup and shutdown | 1 | Loader entry points identified. Full startup and teardown sequences remain open. |
| File and archive loading | 2 | Character PAK2 layout and text BIN decoding verified. Other archives and fallback paths remain open. |
| Scheduler and frame loop | 1 | All 89 PC task registrations mapped. Frame order and lifecycle behavior remain open. |
| Level loading and entity dispatch | 2 | Entity layout and dispatch, 819 spawn groups, and 57,498 exported event links. Further tags and runtime lifecycles remain open. |
| World geometry and streaming | 0 | Terrain, collision, and streaming behavior need mapping. |
| Navigation and path data | 2 | Gorge tag-173 points traced through spline loading, cumulative distance and patrol completion. World navigation and pathfinding remain open. |
| Campaign progression | 1 | Progress values and menu behavior mapped. Full progression across all three maps remains open. |
| Quests and objectives | 2 | Gorge readiness and champion-related paths traced. Remaining campaign quest trees remain open. |
| Battle staging and victory | 2 | Gorge start, waves, and victory counters traced. Other battle stages and outcomes remain open. |
| Character spawning and binding | 2 | Spawn group inputs and live character resource binding traced. Other spawn variants remain open. |
| Squad behavior and tactics | 2 | Wave activation traced through squad startup and dispatch of the configured first patrol, whose completion queues draw-weapon. Squad-specific target selection and first attack remain open. |
| Individual AI | 2 | A target-selection path is traced from candidate registration through filtering and distance comparison to the controller target write. The gameplay events using it remain open. |
| Combat and enemy encounters | 1 | Attack values, standard death processing, and champion dispatch mapped. Full player and enemy combat flows remain open. |
| Items, pickups, and inventory | 2 | Battle Horn award-to-inventory and health pickup paths traced. Other item lifecycles remain open. |
| PC controls | 2 | Xbox 360 B traced from DirectInput input state to the matched-combat climb-on check. Other command bindings and input variants remain open. |
| Camera | 2 | Follow-camera preset traced through camera construction and per-frame position output. Full mode and obstruction behavior remains open. |
| UI and localization | 2 | Main-menu script branches and localized labels traced from the saved progress value to Continue availability and New Game+ labeling. Full menus and HUD behavior remain open. |
| Saves and checkpoints | 1 | Autosave options and portions of the save transfer and payload traced. Complete restore behavior remains open. |
| Character models and skeletons | 2 | Skarin packed vertices, weights and hierarchy traced into an assembled body mesh in Blender. Accessory bone poses and other model families remain open. |
| Character animation | 2 | Front-end standing clip traced from the bank directory through all 21 source poses to a frame-checked Blender loop. Other clip families and transitions remain open. |
| Rendering, materials, and effects | 1 | Skarin diffuse textures identified. Render passes, materials, and effects remain open. |
| Audio and music | 0 | Audio formats, playback, and mixing need verified native coverage. |
| Cutscenes and cinematics | 1 | Gorge cutscene startup event traced. Playback, skipping, and sequencing remain open. |
| Platform services and achievements | 1 | REA identifies the Steam imports and Ghidra locates native references to initialization, callback dispatch, and shutdown. Achievement behavior remains open. |

Update the score when a scope meets the next evidence threshold.

## Steam platform calls

REA's PE import inventory identifies `SteamAPI_Init` at IAT slot `00696454`, `SteamAPI_RunCallbacks` at `00696460`, and `SteamAPI_Shutdown` at `00696464`. The Ghidra instruction listing confirms an indirect call to Init at `00427c61`, an import thunk for RunCallbacks at `004f4180`, and an indirect call to Shutdown at `0056057f`. The listing also identifies `004f51d0` loading the callback registration and unregistration imports. Runtime dispatch and achievement IDs remain open.
