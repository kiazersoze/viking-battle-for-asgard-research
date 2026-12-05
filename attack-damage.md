# Attack damage definitions

The shipped character battle files are under data\chr_info\battleinfo. Their loose BIN copies decode with XOR 0x08. The following behavior was traced in the Steam executable.

- DUPLICATE_ATTACKS_FROM_CHARACTER (token 0x87 in this parser) copies all 239 attack damage and impact entries from the source attack set, together with the source default damage and impact values.
- Weapon_Damage (token 0x82) reads an attack name, a 16-bit damage amount, and an optional impact type.
- A named attack writes that attack record. If its impact type is omitted, it uses the current default impact type. Attack aliases with IDs below 0xAE are adjusted by adding 0x3F before indexing.
- Weapon_Damage ATTACK_SET_DEFAULT fills all 239 entries in an un-inherited set. In an inherited set it replaces inherited default damage and impact components separately when the entry still matches the old default component. This preserves entries whose individual components already differ.

The default chain configured in the files is DEFAULTS at 0, THE_PLAYER at 35, and THE_PLAYER_USING_SWORD and THE_PLAYER_USING_AXE at 80. These are base values before runtime modifiers. For example, the sword definition gives ANIM_JUMPING_ATTACK_STANDARD (0x122) a base of 150, and ANIM_ATTACK_COMBO_B0 through B2 (0xF2–0xF4) bases of 200, 300, and 500.

The 12-byte runtime record begins at 00938620 plus 12 times the table index. The writer at 00626B70 stores damage at record offset 0, impact type at offset 4, and clears the byte at offset 8. The meaning of the cleared byte remains open.

## Hit event to health update

The event constructor at `004597c0` installs vtable `006e8818`. Its slot `+0x0c` at `0052d140` computes the event's damage into its 16-bit field at `+0x08`. One branch reads the attack table via `0042f1f0` and then applies the event's modifiers. Other branches take a character-derived damage value. The event's slot `+0x1c` at `005dd160` passes that same field to the recipient's damage wrapper at `00557500`.

The wrapper applies eligibility gates and calls `005d3180` on the accepted branch. The health routine at `004745e0` subtracts the damage, applies a context-dependent lower bound, and writes the result to its health component at `+0x38`. The event records whether the resulting health was zero at `+0x1a`. A positive-to-zero transition in `005d3180` calls the character death routine. This traces one native hit event to a health write and death dispatch. Other combat event variants and live validation remain open.
