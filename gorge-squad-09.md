# Gorge enemy squad 09

Wave 03 message 7536 activates tag-76 group 7921 immediately and enables the next wave counter one second later. Group 7921 requests 32 members of type 3, `BAD_GRUNT_1`. Its first membership-mask word is `0x10`, the mask bit for the [Gorge enemy counter](gorge-victory.md).

## Spawn and formation setup

Group activation enters `00547170` through vtable slot `+0x10`. It resets runtime state with `005d06e0`, prepares formation data with `00588250`, and calls `0057dde0` for member setup. The formation initializer at `00472c90` receives a configuration block and member count, then selects a formation implementation. The level names marker A (7928) on the group record. Exact per-member placement and formation shape remain open.

## Configured orders

| Record | Order | Configured successor |
| --- | --- | --- |
| 7924 | Patrol 01, uses spline 8094 | 7925 |
| 7925 | Draw weapon | 7926 |
| 7926 | Patrol 02, uses spline 8090 | 7927 |
| 7927 | Guard at marker B (7292), with target acquisition area 7853 | None configured |

The group stores 7924 in file field `+0xe4`. The squad-patrol factory at `0058be80` reads its spline at `+0x88` and binds the activity to the owning group using file field `+0x60`. Draw-weapon and guard records also name group 7921 as owner.

## How the squad switches orders

Patrol and guard share the activation method at `005a71e0`. It hands the activity to `00603220`, which stores it in the squad's pending slot at `+0x3b4`. The group update at `004b7dd0` checks the pending slot and the member counts before calling the transition routine at `00416790`. That routine invokes the old activity's exit callback and the new activity's entry callback, then moves the pending pointer to the current slot at `+0x3b0` and clears the pending slot.

The patrol entry callback at `00579f90` applies movement configuration to the group. The guard entry callback at `005f88f0` resolves its marker entity and applies the marker position to the squad. The guard update at `005fd5a0` compares squared horizontal distance to that marker before advancing its local state. For squad 09, the guard marker ID is 7292. The specific caller that queues patrol 01 after spawn and the first AI attack remain open.


## Patrol routes and completion

Tag 173 stores a point-array offset relative to the second entity-file section at `+0x64` and a point count at `+0x80`. Loader `0050a8a0` passes the array and count to the runtime spline initializer. The initializer at `00470f40` reads 16-byte source points into 32-byte runtime entries, calls a vertical-position adjustment routine, and records cumulative horizontal distances. Both Gorge squad 09 arrays fit within the shipped section.

| Order | Spline record | Point count | Horizontal length in game units |
| --- | ---: | ---: | ---: |
| Patrol 01 | 8094 | 33 | 31.62 |
| Patrol 02 | 8090 | 49 | 47.51 |

Patrol startup resolves the spline, applies its position to the squad, and stores the resolved entity as the group's movement target. Patrol 01 uses mode 15 from record offset `+0x8c` and calls the separate formation setup path at `005af3c0`. Its update at `004302b0` dispatches the common successor when group count `+0x408` is at least `+0x3fa - +0x3fe` and the latter difference is positive. For record 7924 the successor is draw-weapon record 7925. Patrol 02 uses mode 1 and goes through the regular movement update, where path progression and additional completion checks precede its guard successor. The initial event that queues patrol 01 and the downstream first attack decision remain open.
