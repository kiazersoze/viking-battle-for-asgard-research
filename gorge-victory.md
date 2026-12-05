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

The cutscene activity message 7887 enables the first counter. In tag 86 mode 4, the constructor at `00567d60` reads the threshold from file offset `+0x64` and the table index from `+0x80`. All five counters in the table have the one-shot field at `+0x84` enabled. The evaluator at `006284d0` fires when the unsigned table value is at or below its threshold. It dispatches the output entity from common record offset `+0x38` and then disables itself for these one-shot records.

## Which characters contribute to the final counter

The game's 256 counters are indexed by bits in a 32-byte character membership mask. For tag 1 character records, the loader copies file offsets `+0xbc` through `+0xdb` into the spawn configuration. The live initializer copies that mask to character offset `+0x464` and registers it with the table at `00802ad8`. The increment helper `004e2d40` adds one for each set bit. The decrement helper `00620000` subtracts one for each set bit. Character teardown calls the decrement helper and clears the mask. Other callers can change live membership without tearing down the character.

In Level 01, 1,080 tag 1 records carry first-word bit `0x10`, which maps to counter index 4. All 1,080 are named Gorge skirmish enemies. This includes 1,000 reinforcement records, 32 records each for NPC squads 09 and 10, 15 archers, and one hornblower. For example, hornblower record 77 has the bit set. These are authored records. The count at a particular moment depends on which characters are active and retain the bit.

### Removal on lethal damage

The damage routine at `005d3180` calls the health update and invokes `006044f0` when positive damage leaves health at zero. In the standard death branch, `006046d9` passes the character's entire current membership mask to `00528240`. That routine intersects the removal request with existing membership, decrements the corresponding counters, and removes those bits from the stored mask. A counted Gorge enemy on this path therefore stops contributing when normal death processing runs. Later teardown sees those bits cleared. See the lethal damage and counter trace.

### Deferred death path

The tag 32 entity factory at `004cf410` constructs the class whose virtual method `004b4c70` sets the character's deferral byte at `+0x4c4`. It also marks a pending-death bit at `+0x40` in the character's state object when the object exists. If death processing encounters the deferral byte, it bypasses the immediate counter removal. The state handler at `004dd560` tests the pending bit, clears the deferral byte, and calls `006044f0` again before clearing the pending bit. A separate cleanup routine at `005c1a00` also clears the deferral byte and can re-enter death processing. The counter update happens when the standard death branch runs on that later call.

A scan of the three campaign maps and front-end `TEST.ENT` files found zero tag 32 records. This establishes the alternate mechanism in the PC executable and leaves its use in live Gorge gameplay unverified. See the deferral trace.

See the membership writer trace and character mask load trace.

## Other routes

The level has a use marker, 8049, with 8051 as its output. The use-marker state machine at `00584a30` can dispatch that target at `00584b9e`. Message 8051 removes enemy spawners and queues 7446 after one second. The separate end-skirmish message 8010 also queues 7446 after one second. These are static script paths.

The native trace records the constructor, counter evaluator, and use-marker dispatch. The event export generated with the repository script contains the existing message and relay links.
