# Campaign progress and the main menu

game_progress is the little-endian 32-bit word at offset 0x04 in the 0x3e00-byte state buffer.

| Value | Verified menu behavior |
| --- | --- |
| 0 | Continue Saved Game is dimmed and unavailable. New Game receives focus. |
| 1 | Continue Saved Game is available. The new-game entry is labeled New Game. |
| 2 | Continue Saved Game is available. The new-game entry is labeled New Game+. |

The UI resets the value to 0 on title screen and boot-up entry. The user-save path sets it to 1 when autosave is wanted and preserves 2. Native routine 005732e0 likewise preserves 2 or sets 1 before calling the save writer when its autosave guards pass. The writer at 00557d80 copies the property into the saved buffer on its normal write branch.

Evidence comes from decoded ui_script.bin lines 108–116, 158–172, 196–211 and 435–444, English Globals.bin lines 1390–1397, and the native trace. The event that first sets 2 and the locations of individual objective flags are still open.

## Camp Gorge completion state

In Level 01, camp-clear message 10588 invokes action 29798, which sets saved boolean 10564. The native true-action handler writes both the live flag and its save-table entry. On later area entry, message 10562 triggers condition 10563, which reads that flag. It dispatches 10565 for a completed camp or 10566 for an incomplete camp. The incomplete route reaches initializer 10488. The tag-150 loader can restore the flag from the save table, connecting the cleared camp to the branch taken after restore. This is the Camp Gorge progression path. Other settlements and the New Game+ transition remain open.
