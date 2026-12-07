import { closeSync, fstatSync, openSync, readSync, readdirSync } from 'node:fs';
import { extname, join, relative, resolve } from 'node:path';

function* archives(directory) {
    for (const item of readdirSync(directory, { withFileTypes: true })) {
        const path = join(directory, item.name);
        if (item.isDirectory()) yield* archives(path);
        else if (item.isFile() && extname(item.name).toLowerCase() === '.pak') yield path;
    }
}

function readAt(file, length, position) {
    const bytes = Buffer.alloc(length);
    if (readSync(file, bytes, 0, length, position) !== length) throw new Error('Short read');
    return bytes;
}

function inspect(path) {
    const file = openSync(path, 'r');
    try {
        const magic = readAt(file, 4, 0).toString('ascii');
        const byteLength = fstatSync(file).size;
        if (magic === 'MPAK') return inspectMpak(file, byteLength);
        if (magic !== 'PAK2') return null;
        const header = readAt(file, 16, 0);
        const pathBytes = header.readUInt32LE(4);
        const count = header.readUInt32LE(8);
        const alignment = header.readUInt32LE(12);
        let previousEnd = 16 + pathBytes + count * 4;
        if (previousEnd > byteLength || !alignment || (alignment & (alignment - 1))) {
            throw new Error('Invalid table size or alignment');
        }
        const paths = readAt(file, pathBytes, 16);
        const offsets = readAt(file, count * 4, 16 + pathBytes);
        let cursor = 0;
        for (let index = 0; index < count; index++) {
            const terminator = paths.indexOf(0, cursor);
            if (terminator <= cursor) throw new Error(`Invalid path at entry ${index}`);
            cursor = terminator + 1;
            const start = Math.ceil(previousEnd / alignment) * alignment;
            const end = offsets.readUInt32LE(index * 4);
            if (end < start || end > byteLength) throw new Error(`Invalid payload at entry ${index}`);
            previousEnd = end;
        }
        if (cursor !== paths.length || previousEnd !== byteLength) {
            throw new Error('Tables or payloads did not consume the file');
        }
        return { format: magic, count, alignment, byteLength };
    } finally {
        closeSync(file);
    }
}

function inspectMpak(file, byteLength) {
    const bytes = readAt(file, byteLength, 0);
    const version = bytes.readUInt32LE(4);
    const count = bytes.readUInt32LE(8);
    if (version !== 1) throw new Error(`Unexpected MPAK version ${version}`);
    let cursor = 12;
    const payloads = [];
    for (let index = 0; index < count; index++) {
        const terminator = bytes.indexOf(0, cursor);
        if (terminator <= cursor || terminator + 9 > byteLength ||
            !bytes.toString('ascii', cursor, terminator).endsWith('.phn')) {
            throw new Error(`Invalid phoneme directory entry ${index}`);
        }
        payloads.push([bytes.readUInt32LE(terminator + 1), bytes.readUInt32LE(terminator + 5)]);
        cursor = terminator + 9;
    }
    const directoryEnd = cursor;
    for (const [offset, size] of payloads) {
        if (offset !== cursor || offset + size > byteLength) throw new Error('Invalid MPAK payload span');
        cursor = offset + size;
    }
    if (cursor !== byteLength) throw new Error('MPAK payloads did not consume the file');
    return { format: 'MPAK', version, count, directoryEnd, byteLength };
}

if (process.argv.length !== 3) throw new Error('Usage: node check-pak-archives.mjs <game directory>');
const root = resolve(process.argv[2]);
const results = [];
for (const path of archives(root)) {
    const result = inspect(path);
    if (result) results.push({ path: relative(root, path), ...result });
}
if (!results.length) throw new Error('No PAK2 or MPAK archives found');
console.log(JSON.stringify(results, null, 2));
