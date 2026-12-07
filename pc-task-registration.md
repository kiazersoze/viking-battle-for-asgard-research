# PC task registration

The callback table accounts for all 89 unique task names in the shipped PC `tasks.bin`. The executable supplies 86 callback addresses and three null callback arguments. The null entries are `RENDER_SHADOWS`, `RENDER_MAIN`, and `CHARACTER_SOLIDS_RENDER`, all marked manual in the configuration.

The x86 registration stubs push the callback address or zero, push the task name, set ECX to the task record address, and call `005da340`. The addresses in the table are executable virtual addresses. The names recovered from the stubs were compared case-sensitively with the decoded task declarations, with no unmatched names on either side.

The common registration function at `005da340` copies the name to the start of the task record, stores the callback at `+0x40`, and appends the record pointer to the table at `00a3ba70`. The registry count is at `00a3d284`.

The parser at `0062b600` calls `004fc400` to match each declaration and dependency against registered task names. It stores task type, thread selection, call count and priority at record offsets `+44`, `+48`, `+4c` and `+54` (hex). It links both directions, storing prerequisites at `+9c` with count `+dc` and dependents at `+58` with count `+98`.

The configured AI sequence starts with `AI1` (`005c9d90`), then `AI2` (`00415540`). `AI_START_THINK` (`00619ba0`) depends on both `AI2` and `CAMERA_UPDATE`. `AI_PROCESS_ACTIVITIES` (`00450f90`) follows it. All three combat movement tasks depend on `AI_COMBAT_MANAGER_MAIN`. MOVE2 and MOVE3 register the same callback at `0058d770` under separate task records.

Manual task callers and the selection path for `tasks_aithread.bin` remain open.

All 86 non-null callback registrations are now labeled in the Viking Ghidra project. They resolve to 77 distinct function entry points. The two shared callbacks retain the task aliases at the same address.

## Runtime dispatch and completion

Scheduler tick `00571f50` calls `004fa0b0` to walk the registration table and initialize per-tick job counts and prerequisite state. For the callback-controlled count value `0x20000000`, initialization calls the registered callback with `-1` to get the count. For `0x10000000` it uses one.

Dispatch helper `004c5110` checks for a callback at record `+0x40` and calls it with a zero-based job index when dispatch is requested. If prerequisites remain, the helper can run ready work through `004cd020` before calling the selected task. Afterward it decrements the packed state at `+0xec`. When the task completes, it decrements each dependent's prerequisite count and queues the dependent when the final prerequisite clears. The queue choice depends on the task's thread selector at `+0x48`.

This verifies a representative scheduler tick through callback invocation and dependency release. The alternate configuration and manual render task entry points remain open.
