# PC engine and Steam lifecycle

The runtime entry reaches `0059a770`. It calls the platform and configuration initializer at `005f5d10`, then enters `0044ad20` only on success. The initializer calls `SteamAPI_Init` through `00427c60`. The failure path displays a Steam error. The success path prepares the Windows configuration directory and loads configuration before the normal loop.

In the normal branch, `0044ad20` loads the level definitions, initializes the scheduler, and repeatedly calls the frame pacing helper, `SteamAPI_RunCallbacks`, and the game state manager at `005b7fa0`. The pacing helper uses the Windows performance counter and carries timing remainder between iterations. When the game state manager returns zero, the loop ends and the normal teardown invokes `00560570`, which cleans up Steam objects before calling `SteamAPI_Shutdown`.

During initialization, `004f51d0` registers four callback IDs, `0x44d`, `0x44e`, `0x44f`, and `0x14b`. It unregisters an existing registration before replacing it. On normal teardown, `00598540` unregisters all four callbacks. Alternate startup and shutdown paths remain open.


## Achievement dispatch

Viking's achievement table at `007cc400` has 50 entries at a 12-byte stride. The first name pointer is in the executable data and startup code initializes the remaining pointers. The callback loop at `004ba930` walks the same range and caches the result of a Steam stats query for each name. All 50 achievement names and addresses were recovered, including the battle kill milestones at indices 46–49.

Achievement dispatch at `0043bcd0` looks up the entry by index. It returns early when the Steam stats interface is unavailable or the entry is disabled or unready. When ready and still locked, it passes the achievement name to the Steam stats interface at vtable slot `+0x1c` and submits the change through slot `+0x28`. If the cached entry is already unlocked, the function returns success without submitting it again. Character death processing reaches callers that request the battle and champion kill achievements. Trigger conditions for every entry and live Steam outcomes remain open.
