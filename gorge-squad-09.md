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

The patrol entry callback at `00579f90` applies movement configuration to the group. The guard entry callback at `005f88f0` resolves its marker entity and applies the marker position to the squad. The guard update at `005fd5a0` compares squared horizontal distance to that marker before advancing its local state. For squad 09, the guard marker ID is 7292.

## Starting the first patrol

The tag-76 factory reads the first activity ID from file offset `+0xe4`. The group initializer copies it into runtime offset `+0x130`. For record 7921 this is patrol record 7924. After setting up members, the group start code reaches `0061f620`. That routine either enters `006017b0` directly or sets state 4 for the group update to enter it after a readiness check. At `0060182a`, the routine dispatches the entity ID from `+0x130`, passing the squad as the sender. The patrol then uses the pending-activity slot and transition described above.


## Guard target acquisition area

Guard record 7927 supplies area ID 7853 at file offset `+0x88`. The guard factory stores it at runtime offset `+0x48`. Marker B is a separate field. Area 7853 is a tag-112 entity with one spatial entry in the second section at relative offset 527456. The entry contains an origin and two local bound vectors. The origin is approximately `(39.26, 48.92, -37.58)`, with local X bounds of about ±10.88 and Z bounds of about ±11.26 game units.

The area factory at `0045afe0` passes record field `+0x88` to the area constructor as a faction selector. For this area the selector is 4. When a character enters the area, the handler at `005090e0` checks the character's death flag and the faction relation table at `007df280`. Depending on the relation, it routes the character to one of two handlers for the area's character collection. One branch also notifies the character's attached controller when the area registration succeeds. The area exit handler removes the character and can notify the controller again. The use of the guard's area reference to select a specific opponent and issue the first attack is still open.

The two faction paths insert character pointers from opposite ends of a shared array, with overlap counts for repeated entries. The area exposes the low-end count through virtual slot `+0x1a4` and an indexed pointer through `+0x1a8`. The entity containment query at `0061fe70` enumerates these contributed entries and checks for the requested character, including recursive checks for nested entities.

The low-end path queues AI message `0x40000100` with value 1 on a new registration and value 0 on final removal. The dispatch branch at `0054afd2` uses that value, current AI state, and a character eligibility check to gate downstream message `0x400`. This establishes an area-to-AI notification path. The selection of the squad's first opponent and attack is still open.

### What the downstream message does

The outgoing `0x400` payload carries the sender controller's existing character pointer from `+0x08` and a state value. The destination queue is at `+0xa0` in the linked AI object. Several native consumers handle the message. At `004a0499`, values 1 and 0 set and clear bit 2 at receiver offset `+0x1b` only if the message character matches the receiver's existing pointer. The receiver at `0057ea27` likewise checks the existing pointer before updating its state. Other handlers adjust controller flags or clear the tracked character for a matching or null payload with value 2.

The traced message carries an already tracked character and updates controller state. The `0x1000` branch at dispatcher `0054ab30` can accept a non-null candidate when the controller has no target and `00433c60` accepts the candidate. Setter `006027e0` stores the pointer at `+0x08` and its identity at `+0x60`.

## Patrol routes and completion

Tag 173 stores a point-array offset relative to the second entity-file section at `+0x64` and a point count at `+0x80`. Loader `0050a8a0` passes the array and count to the runtime spline initializer. The initializer at `00470f40` reads 16-byte source points into 32-byte runtime entries, calls a vertical-position adjustment routine, and records cumulative horizontal distances. Both Gorge squad 09 arrays fit within the shipped section.

| Order | Spline record | Point count | Horizontal length in game units |
| --- | ---: | ---: | ---: |
| Patrol 01 | 8094 | 33 | 31.62 |
| Patrol 02 | 8090 | 49 | 47.51 |

Patrol startup resolves the spline, applies its position to the squad, and stores the resolved entity as the group's movement target. Patrol 01 uses mode 15 from record offset `+0x8c` and calls the separate formation setup path at `005af3c0`. Its update at `004302b0` dispatches the common successor when group count `+0x408` is at least `+0x3fa - +0x3fe` and the latter difference is positive. For record 7924 the successor is draw-weapon record 7925. Patrol 02 uses mode 1 and goes through the regular movement update, where path progression and additional completion checks precede its guard successor. The first AI attack decision remains open.

## Candidate selection and registration

REA found 28 references to target setter `006027e0`. At `004c49c0`, the selector scans eight buckets in the owning character's embedded object at `+0x770`. Bucket heads are spaced 20 bytes apart from embedded offset `+0x13c`. The selector skips the current target, filters candidates through `00622880`, and assigns the eligible candidate with the smallest squared horizontal distance below its cutoff. If no candidate passes, the current target remains in place.

Registration at `0048bb00` selects the bucket and calls `00478540` to insert the character into a doubly linked list. Character offsets `+0x83c` and `+0x840` are its next and previous links. Removal at `00577340` updates the adjacent links or the head and decrements the count. REA found two references to registration. Ghidra confirmed a direct call at `00606d48` and a jump at `005143e0`. Which route the Gorge guard uses, and the squad's first opponent and attack, remain open.

### Reciprocal targeting

REA and Ghidra found references to registration thunk `005143e0` from the target setter and the AI dispatcher. The setter registers its controller's own character in the selected target's embedded list at `+0x770`. When A targets B through this path, B can consider A in its own nearest-alternate selection.

Dispatcher message `0x40004000` can also register the owning character against its existing target. The sender at `00491d73` can remove an existing registration before sending the message. The guard arrival callback reaches squad placement and counter updates at `004d1250`. The initial opponent and first attack for Gorge squad 09 remain open.

## Guard arrival and member AI

### Guard arrival for record 7927

The tag-201 factory at `0051eb50` constructs the guard object and initializes its configuration at `+0x3c` through `00516300`. This maps file field `+0x88` to the guard's area ID at `+0x48`, file field `+0x94` to its marker ID at `+0x50`, and the predicate `file[+0xa4] != 0` to the arrival option at `+0x3d`. The constructor installs vtable `006ff650`, which supplies guard entry, exit, and update at slots `+0x1b4`, `+0x1b8`, and `+0x1c0`.

When the guard is in state 0 and the squad is strictly within 10 horizontal game units of marker 7292, the update enters state 1 and runs its formation and facing helpers. It then sets state 2 and passes the arrival option to `004d1250`. Record 7927 has zero at file offset `+0xa4`, so this call skips the nonzero-option placement rebuild and can clear the squad's placement mode at `+0x429`. The guard exit callback also passes zero to that helper. This resolves the behavior at the marker for the shipped record. The area-based first target and attack remain open.


Ghidra now has a 128-byte `RuntimeSquadGuardActivity` type with named fields for the squad pointer, placement option, target area ID, marker ID, resolved marker, and arrival state. Both the entry and update callbacks take this type in ECX. Reopening the project verified the signatures and the decompiler showed the named fields. These callbacks use the marker and arrival state directly. The consumer of `targetAreaId` may sit elsewhere in the activity or squad logic and remains unresolved.

### How squad members receive the guard order

The member activity handoff at `005fbb80` reads the squad's active order at `+0x3b0`. The guard constructor sets the order kind to `0x39`, which the handoff maps to member state `0x10`. The member dispatcher `00509da0` runs that state's handler at `00580b70`. Before arrival, guard state 0 sends the member to state `0x11`. Once the guard reaches state 1 or 2, it switches the member to `0x12` and runs `00514b70`. This handler uses the resolved marker, per-member placement, and squad configuration, with a fallback to the member's saved position when the marker is unavailable.

The active-order offset scan found a read of `+0x48` at `0041f9a0`. Its caller handles member state `0x1e`, and the value goes to `004b2180`, which tests it against `0x0e`. The active-order handoff maps order kind `0x5f` to state `0x1e`. This read therefore does not establish a consumer for guard kind `0x39` or target area 7853.

### Spatial target search

The guard member’s state-`0x12` handler forwards its desired position and facing to the movement code. A separate combat controller update at `005bf5a0` can reach `00451330` through `00588df0`. This search can run with an empty current-target pointer. It initializes a spatial character iterator through `00507290`, filters candidates by range, facing, and eligibility, and passes the closest passing candidate to `006027e0`. Its source is a world spatial iterator, distinct from the reciprocal targeting buckets used by `004c49c0`.

The connection between squad 09's members and the combat controller mode that runs this search remains unverified.
