"""Export verified messages, relays, actions, and conditions from Viking PC TEST.ENT."""

import argparse
import csv
import struct
from pathlib import Path


def read_word(data, offset):
    return struct.unpack_from("<I", data, offset)[0]


def load_records(data):
    version, length, start, end, strings, count = struct.unpack_from("<6I", data)
    if version != 132 or length != len(data) or not 48 <= start <= end <= strings <= length - 4:
        raise ValueError("Unexpected TEST.ENT header")
    records = []
    cursor = start
    for _ in range(count):
        if cursor + 8 > end:
            raise ValueError("Truncated record header")
        size, tag = struct.unpack_from("<2I", data, cursor)
        if size < 8 or size % 16 or cursor + size > end:
            raise ValueError(f"Invalid record size at {cursor:#x}")
        records.append((cursor, size, tag))
        cursor += size
    if cursor != end:
        raise ValueError("Record count and section boundary disagree")
    return records, end, strings


def record_name(data, record, string_base):
    offset, size, _ = record
    if size < 0x30:
        return ""
    start = string_base + read_word(data, offset + 0x2c)
    if start >= len(data):
        return ""
    end = data.find(b"\0", start)
    if end < 0:
        return ""
    value = data[start:end]
    return value.decode("ascii") if all(32 <= byte < 127 for byte in value) else ""


def event_links(data, records, index, section_start, section_end):
    offset, size, tag = records[index]
    if tag == 5:
        if size < 0x58 + 4:
            raise ValueError(f"Truncated message {index}")
        count = read_word(data, offset + 0x58)
        if count > (0xcc - 0x5c) // 4 or (count and 0xcc + (count - 1) * 12 + 4 > size):
            raise ValueError(f"Invalid message link count in record {index}")
        for slot in range(count):
            delay = struct.unpack_from("<f", data, offset + 0x5c + slot * 4)[0]
            yield "message", slot, read_word(data, offset + 0xcc + slot * 12), delay
    elif tag in (12, 24):
        fields = 0x64 if tag == 12 else 0x68
        if size < fields + 8:
            raise ValueError(f"Truncated target list {index}")
        relative_offset, count = struct.unpack_from("<2I", data, offset + fields)
        start = section_start + relative_offset
        if start + count * 4 > section_end:
            raise ValueError(f"Record {index} points outside the second section")
        kind = "relay" if tag == 12 else f"action_{read_word(data, offset + 0x58)}"
        for slot in range(count):
            yield kind, slot, read_word(data, start + slot * 4), ""
    elif tag == 19:
        if size < 0x74:
            raise ValueError(f"Truncated counter {index}")
        for kind, field in (("counter_reached", 0x38), ("counter_threshold_source", 0x70)):
            target = read_word(data, offset + field)
            if target:
                yield kind, 0, target, ""
    elif tag == 23:
        if size < 0x5c:
            raise ValueError(f"Truncated entity action {index}")
        target = read_word(data, offset + 0x38)
        if target:
            opcode = read_word(data, offset + 0x58)
            kind = {22: "set_true", 23: "set_false"}.get(opcode, f"action_{opcode}")
            yield kind, 0, target, ""
    elif tag == 73:
        if size < 0x90:
            raise ValueError(f"Truncated cutscene {index}")
        target = read_word(data, offset + 0x8c)
        if target:
            yield "cutscene_start", 0, target, ""
    elif tag == 151:
        if size < 0x12c:
            raise ValueError(f"Truncated condition {index}")
        for kind, field in (("true_branch", 0x60), ("false_branch", 0x6c)):
            target = read_word(data, offset + field)
            if target:
                yield kind, 0, target, ""
        for slot in range(15):
            target = read_word(data, offset + 0x78 + 12 * slot)
            if target:
                yield "condition_input", slot, target, ""
    elif tag == 242:
        if size < 0x70:
            raise ValueError(f"Truncated map icon {index}")
        target = read_word(data, offset + 0x6c)
        if target:
            yield "map_selection", 0, target, ""


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("env", type=Path, help="Installed game's data/ENV folder")
    parser.add_argument("output", type=Path)
    args = parser.parse_args()
    files = sorted(args.env.glob("*/ENTITIES/test.ent"))
    if not files:
        parser.error("No TEST.ENT files found")

    with args.output.open("w", encoding="utf-8", newline="") as stream:
        writer = csv.writer(stream)
        writer.writerow(("Level", "SourceIndex", "SourceTag", "SourceName", "LinkSlot",
                         "TargetIndex", "TargetTag", "TargetName", "Delay", "LinkKind"))
        for path in files:
            data = path.read_bytes()
            records, section_start, section_end = load_records(data)
            names = [record_name(data, record, section_end + 4) for record in records]
            level = path.parent.parent.name
            count = 0
            for index, (_, _, tag) in enumerate(records):
                for kind, slot, target, delay in event_links(data, records, index, section_start, section_end):
                    if target >= len(records):
                        raise ValueError(f"{level} record {index} points to missing record {target}")
                    writer.writerow((level, index, tag, names[index], slot,
                                     target, records[target][2], names[target], delay, kind))
                    count += 1
            print(f"{level}: {count} links")


if __name__ == "__main__":
    main()
