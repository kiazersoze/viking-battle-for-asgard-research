# World collision segment query

The Steam PC executable's world query at `005087c0` accepts a segment origin and displacement. It returns a hit flag and, on success, the selected hit record. The camera's overhead clearance check is a verified caller. This static trace covers the grid lookup through the returned collision result.

## Cell traversal

- The query adds 512 to both horizontal coordinates of each endpoint. Coordinates below zero after translation clamp to zero. Values at or above 1,024 clamp to approximately 1,023.999.
- Helper `005ae6c0` converts each adjusted coordinate to an integer and shifts it right four bits, yielding 16-unit cell indices. The endpoints are resolved before traversal. When they share a cell, the query checks that cell once.
- Helpers `004137b0` and `004ce270` initialize and advance the grid walk. The advance compares the next horizontal cell boundary distances and stops when it reaches the destination indices. An optional output receives the number of examined cells.

## Hit selection

- Cell helper `00545500` gets an index range, walks 48-byte candidate records, and decodes each candidate's 16-byte packed bounds. It rejects candidates whose bounds do not overlap the query bounds or whose flags match the supplied exclusion mask.
- Narrow-phase helper `004478f0` resolves the candidate's packed plane data, computes entry and exit fractions from the segment's direction relative to each plane, and rejects incompatible intervals. A successful hit supplies a fraction and its limiting plane.
- The cell helper reconstructs the hit position as origin plus displacement times the selected fraction. The grid query keeps the smallest fraction across cells and reports failure when every cell misses.

Terrain loading, cell population, and other collision query variants remain open.

REA independently decompiled all five requested routines in a single batch. Ghidra saved the names `QueryWorldSegment`, `QueryCellSegment`, and `ClipSegmentAgainstCollisionPlanes` in the local project.
