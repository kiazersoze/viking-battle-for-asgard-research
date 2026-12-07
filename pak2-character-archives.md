# PAK2 character archives

Verified against chr_info.pak and chr_mdls.pak in the Steam PC build. Header and table integers are unsigned 32-bit little-endian.

| Location | Contents |
| --- | --- |
| 0x00 | ASCII magic PAK2 |
| 0x04 | Path table size in bytes |
| 0x08 | Entry count |
| 0x0C | Payload alignment. All five shipped PAK2 archives use 1. |
| 0x10 | Path table of consecutive NUL-terminated ASCII strings |
| 0x10 + path table size | One absolute, exclusive payload end offset per entry in path order |
| End of offset table, rounded up to the payload alignment | First payload |

An entry after the first starts at the previous entry's end offset rounded up to the payload alignment. Subtract the entry's start from its end to obtain its stored size. Ghidra's loader trace at `005c6bb0` shows the rounding expression before constructing each entry. It also checks the header read and version and runs cleanup on the failure path.

Both tables were parsed to their exact boundaries and the last payload ended at EOF. All 900 entries matched the installed data.

- chr_info.pak contains 239 entries. Of these, 119 matched loose files byte for byte. The other 120 are archived TXT files that matched their loose BIN counterparts after XOR with 0x08.
- chr_mdls.pak contains 661 entries. All matched the loose files byte for byte.

## World animation archives

The same layout validates the three shipped `WORLD/big_anims.pak` files. The directory counts are 53, 95, and 90 for Level 01, Level 02, and Level 03 respectively. Across all five PAK2 files, the checker verified **1,138** entry spans, exact path table consumption, and that the last payload ends at EOF.

Run `node check-pak-archives.mjs "<Steam game directory>"` from `VikingAnalysis` to reproduce the structural check. It selects archives by their magic and opens them read-only.

## Facial phoneme archives

The four shipped facial archives use `MPAK`. The 12-byte header has the magic, a 32-bit little-endian value of 1, and a 32-bit entry count. Each directory entry is a NUL-terminated phoneme file path followed by its absolute 32-bit payload offset and 32-bit length. The checker verified all 3,395 entries across English, French, Italian, and Spanish. In each file the payloads begin immediately after the directory and partition the rest of the archive through EOF.

The native MPAK loader at `00611100` formats `data\\anims\\facial\\%s_phonemes.pak` with the requested language and calls the common file opener. If that open fails, it retries with `English_phonemes.pak`. If both opens fail, it returns before parsing. Once a file opens, it checks the `MPAK` magic and version 1 and exits the parser on a mismatch or a zero entry count. The English fallback happens at the open step. The entry loop reads a name and two 32-bit fields into separate runtime tables, matching the validated directory layout.

Phoneme payload decoding remains open. The four entity animation banks, the font package, and the loading-screen package also use distinct layouts.

Investigation notes
