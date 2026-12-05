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

The group stores 7924 in file field `+0xe4`. The squad-patrol factory at `0058be80` reads its spline at `+0x88` and binds the activity to the owning group using file field `+0x60`. Draw-weapon and guard records also name group 7921 as owner. These links describe the authored order sequence. The runtime handoff into patrol 01 and the first AI attack remain to be traced.
