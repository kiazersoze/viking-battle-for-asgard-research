# Viking: Battle for Asgard reverse engineering

The goal is to reverse engineer and document the full Steam PC game across all three campaign maps, including the engine systems that run them. The project covers missions and battles, AI and combat, models and animation, controller input, UI, and save data.

## Verified so far

- Level entity records and references across all three campaign maps and the front end. The local event exporter resolved 57,498 references.
- The Gorge readiness checks and the map selection path into its opening cutscene and battle mode.
- Caldburgh victory cleanup. Live squad behavior and victory conditions are still under investigation.

The [coverage checklist](coverage.md) scores the documented evidence at **48 of 72 points (66.7%)**. It includes representative paths across engine and game systems. The [Gorge squad 09 notes](gorge-squad-09.md) cover candidate registration and selection. The squad’s first attack remains open.

The [PC movie playback notes](pc-movie-playback.md) cover audio refill, frame rendering, and the stop request.

Newly traced paths include [world collision](world-collision-query.md), [save options](autosave-options.md), and [combat damage](attack-damage.md).

Recent findings cover the [PC engine and Steam lifecycle](pc-engine-lifecycle.md), [task scheduler](pc-task-registration.md), and [PAK2 and facial MPAK archives](pak2-character-archives.md).

See the [battle research notes](gorge-and-battles.md) and [roadmap](ROADMAP.md).

## Reproduce the event export

Use Python 3 and the game data from your own Steam installation.

```powershell
python export_level_event_links.py "C:\path\to\Viking Battle for Asgard\data\ENV" level-event-links.csv
```

The analyzed 32-bit PC executable has SHA-256 `5f5f86ae9f9301140dd4885e1c0a30975429e7844e7aece83509db2d0e59ede0`. Import your local copy into Ghidra, then run `ApplyVikingEntityMap.java` from Script Manager to apply the verified labels and data types. REA independently identified the executable format and hash.

## Contributing

Pick a trace from the roadmap and include the build hash, level and record IDs, and native addresses or reproducible checks. Keep game binaries, game assets, generated data exports, and saves local.
