# Gorge skirmish wave and completion logic

The Level 01 final wave counter, record 7539, can complete the Gorge skirmish. Its event target is 7446, the friendly village activation message. That message fires relay 29095, which dispatches both the Gorge Cave 02 quest completion message 6475 and the skirmish completion message 7166. Message 7166 disables big-battle mode, sets the saved section-completed flag, and dispatches the zone capture relay.

## Wave sequence

Each row lists the mode-4 counter, the index it reads in the runtime counter table at `00802ad8`, the maximum value that fires the counter, and its output event.

| Counter | Table index | Threshold | Output |
| --- | ---: | ---: | --- |
| 7261 | 5 | 0 | 7275, changes guard orders and enables counter 7274 |
| 7274 | 4 | 45 | 7290, spawns enemy squad 08 and enables counter 7289 |
| 7289 | 4 | 40 | 7536, spawns enemy squad 09 and enables counter 7537 |
| 7537 | 4 | 40 | 7538, spawns enemy squad 10 and enables counter 7539 |
| 7539 | 4 | 0 | 7446, activates the friendly village and dispatches completion |

The cutscene activity message 7887 enables the first counter. In tag 86 mode 4, the constructor at `00567d60` reads the threshold from file offset `+0x64` and the table index from `+0x80`. All five counters in the table have the one-shot field at `+0x84` enabled. The evaluator at `006284d0` fires when the unsigned table value is at or below its threshold. It dispatches the output entity from common record offset `+0x38` and then disables itself for these one-shot records. The specific character membership and gameplay events that change table index 4 remain to be verified.

## Other routes

The level has a use marker, 8049, with 8051 as its output. The use-marker state machine at `00584a30` can dispatch that target at `00584b9e`. Message 8051 removes enemy spawners and queues 7446 after one second. The separate end-skirmish message 8010 also queues 7446 after one second. These are static script paths.

The local native trace records the constructor, counter evaluator, and use-marker dispatch. The event export generated with the repository script contains the existing message and relay links.
