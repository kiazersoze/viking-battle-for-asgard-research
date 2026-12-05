# Autosave options block

Offsets are relative to the start of the 0x3e00-byte state buffer for the installed Steam PC build. Values are 32-bit little-endian.

| Offset | Registered script name | Reset value |
| --- | --- | ---: |
| 0x08 | txt_music_options | 0 |
| 0x0C | volume_setting | 10 |
| 0x10 | gamma_setting | 5 |
| 0x14 | txt_camera_options | 0 |
| 0x18 | txt_aim_cam_options | 0 |
| 0x1C | txt_vibration_options | 0 |
| 0x20 | txt_subtitle_options | 0 |
| 0x24 | difficulty | 2 |

Routine 004f1ba0 binds the names to property slots 0x1b0 through 0x1cc. Routine 0041c540 captures their values in offset order, 00615e10 restores them, and 00494700 sets the reset values. Individual numeric choices remain to be mapped.

In the normal write branch, 00557d80 also captures game_progress at offset 0x04. The progress values remain open.


## Save and restore path

The state command dispatcher at `0055e1d0` routes command `0x43` to `004e0b90`. That routine captures the eight live options into the state buffer starting at `008184a0` and calls `005be210`. The writer looks up the filename from the descriptor's selected slot, writes the descriptor's buffer and length with `WriteFile`, and reports success status `0x12` only after a full write.

Command `0x1f` reaches the matching file reader through `0045a7e0`. The reader uses the same filename indexing and descriptor fields and checks the file size and bytes read. Command `0x21` reaches `005e4b80`. On the branch where the saved context string matches the current one, it passes the options at buffer offset `+0x08` to `00615e10`. That function restores all eight properties and calls `0061eff0`, which applies the restored music and volume settings to the audio gains. This is a static trace of the options round trip. No save file was modified or reloaded in-game.


## Difficulty values

At offset 0x24, the new-game menu writes 2 for Normal and 3 for Hard. In decoded data\ui_script.bin lines 281 through 290, the menu binds FE_DIFFICULTY_0 to 2 and FE_DIFFICULTY_1 to 3. Decoded data\text\English\Globals.bin maps those keys to Normal and Hard at lines 1882 through 1887. Both files use XOR with 0x08.

The UI lists On and Off for music, subtitles, and vibration, and four axis choices for the camera. The selected indices for those options have yet to be checked against the menu interpreter.

## Music and volume values

Restoring the options calls 0061eff0. A music option of 0 at offset 0x08 enables the scaled music gain. Any nonzero value mutes that channel. The options menu lists On followed by Off.

The volume setting at offset 0x0C is registered with bounds 0 and 10. The audio code multiplies it by the float at 006c6c24, which reads as 0.1 in the executable. This gives a nominal gain of 0.0 at volume 0 and 1.0 at volume 10. Muting music leaves the other three audio channels on the same volume scale.

Gamma at 0x10 is also registered with bounds 0 and 10. The conversion to display gamma and the stored camera option values remain open.


## Camera menu and PC default

The main camera option at offset 0x14 is displayed in this order in the decoded UI script: Normal, Invert X Axis, Invert Y Axis, Invert Both Axis. The names were verified against the English localization.

In action 0x40, routine 0055e1d0 sets the main camera option to 0 or 2 according to helper 005b4f60. The helper returns zero in this PC executable, so this action sets the option to 0, matching the reset value. The menu order suggests values 0 through 3, but the display lookup or native axis reads are still needed to establish the full mapping. The separate aim camera field at 0x18 is restored independently.
