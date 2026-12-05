# Level event links and Gorge readiness

A local run of the event link exporter produced 57,498 resolved references from the four shipped PC `TEST.ENT` files. The decoder checks record and section boundaries and resolves indices within each map.

| Map | References |
| --- | ---: |
| Level_01 | 13,357 |
| Level_02 | 24,808 |
| Level_03 | 19,223 |
| The_Front_End | 110 |

| Tag | File fields |
| --- | --- |
| 5 | Count at `+0x58`, float delays at `+0x5c + 4i`, target indices at `+0xcc + 12i` |
| 12 | Second-section-relative offset at `+0x64`, count at `+0x68`, contiguous 32-bit target indices in the second section |
| 19 | Counter threshold at `+0x5c`, optional threshold source at `+0x70`, event target at `+0x38`. The evaluator at `0045c2e0` dispatches the event when the count equals the threshold. |
| 23 | Target at `+0x38`, action at `+0x58`. Opcodes 22 and 23 set and clear a boolean on saved-boolean targets. |
| 24 | Action at `+0x58`, second-section-relative target list at `+0x68`, count at `+0x6c`. Uses the same action dispatcher as tag 23. |
| 73 | Optional event dispatched during cutscene startup at `+0x8c`. The runtime dispatch at `005659ec` reads it from object offset `+0x34`. |
| 151 | True and false targets at `+0x60` and `+0x6c`, up to 15 nonzero input indices at `+0x78 + 12i`, mode at `+0x124`, threshold at `+0x128` |
| 242 | Optional target dispatched on map selection at `+0x6c` |

Read `LinkKind` to distinguish condition inputs from events fired on either branch. Generic action kinds retain the numeric opcode.

## Gorge

Level 01 condition 6476 has mode 0. The evaluator at `00421ea0` requires every configured input to be true in this mode. For 6476 the three inputs are the first caged Vikings flag 6878, Hilltop Farm objective 05 completion flag 6374, and Duel Arena objective 01 completion flag 6789. The champion quest completion message 6372 delivers the Horn award and queues 6476 alongside the Horn notification. Other quest completion messages also queue 6476.

The true branch delivers 6428, which sets the Gorge Cave 01 completion flag, clears its active flag, starts Gorge Cave 02 setup, requests the skirmish-ready notification, and requests autosave. Two additional skirmish script messages, 7933 and 8061, point directly to 6428.

The Camp Gorge section has a separate save flag, 10564. On area entry, 10562 queues condition 10563. The incomplete branch reaches 10566 and script initializer 10488, which targets spawner 10508 and enables the village. Camp clear message 10588 sets 10564 and dispatches a three-target capture relay.

## Big-battle state

Tag 267 constructs the 40-byte battle state object. Its activation at `00422810` writes the object pointer to `0090b7a0`, which the camera code uses to select the Battle preset. Its deactivation at `004dcc20` clears the pointer. In the Gorge skirmish, script message 7278 starts cutscene 7268, whose startup event 29077 enables battle object 8069. Completion, player departure, and death scripts reference its OFF action. Counters 8079 and 8082 both have a threshold of one and dispatch separate skirmish-ended messages 8080 and 8081, which also use that OFF action. See the cutscene startup trace, battle state trace, and counter evaluator.

The Gorge Cave 02 setup message 6434 enables map icon 6424. The icon constructor copies relay index 28793 from file offset `+0x6c` to runtime offset `+0x98`, and `0060bb10` resolves it to an entity pointer at `+0x7c`. UI command 43 reaches `00446590`, which checks the selected icon and passes this pointer to the entity dispatcher. The relay delivers both the objective UI script 6628 and the Gorge opening script 7278. The controller button feeding command 43, live squad behavior, and victory evaluation remain open. See the map icon reference resolver, UI command handler, and confirmation dispatch.

At Caldburgh, the opening cutscene script and six checkpoint scripts target ON action 60867, which enables tag-267 object 18182. The boss-end cutscene message 18362 targets relay 61258, which reaches three victory messages. Victory message 17203 disables the battle state, removes the section-six squads, captures the zone, requests autosave, and queues the end-of-level movie.

## Native evidence

REA verified the x86 PE and executable hash. The Ghidra annotation run saved the condition factory and evaluator and the saved-boolean construction and restore routines in the Viking project. The native instruction trace shows the tag dispatch and evaluator. The condition reads the current flag at runtime `+0x1d`. Tag 150 initializes it from file `+0x58` and restores it from the save table. Opcode handlers `0062d120` and `004d2640` update both the live flag and its save-table entry.

