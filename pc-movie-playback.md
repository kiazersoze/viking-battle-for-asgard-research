# PC movie playback and audio output

Verified by static analysis of the Steam PC executable with SHA-256 `5f5f86ae9f9301140dd4885e1c0a30975429e7844e7aece83509db2d0e59ede0`.

REA 7.0.0 decompiled the movie player, the eight-channel buffer constructor and worker, and both refill routines in one verified batch.

## Movie lifecycle

The player at `0050bda0` opens the `data/movies/` root and looks up a name using its caller's movie index. It appends `.usm`, passes the name into the movie context at `01771fec`, and loads `data\movies\subtitles.uni`. A header loop continues until the header query reports success, with a diagnostic branch for decoder status 7. The player then allocates a frame staging buffer. In the main loop it services the decoder and, when a frame is ready, copies it through the staging buffer into alternating output buffers. Decoder statuses 6 and 0 leave the loop. Cleanup stops the decoder, calls a registered completion callback when its guard permits, releases decoder resources and the staging buffer, and disposes of the audio output object when one was created.

The path also compares the selected filename against `viking_credits.usm` and branches during frame processing. The role of that branch and the exact skip input are still open.

## Stop request and thread handoff

Launcher `004960e0` clears the stop flag at `01765348` before starting either the ordinary movie worker or the batch movie worker. REA and Ghidra identify one writer that sets this byte to 1, at `005f2f70`. It is exposed through vtable `0073f324` slot `+0x14` and signals the event at `01765aa4` through `0050e910`. The movie worker checks the flag before calling the decoder stop helper. Cleanup resets the flag. The virtual caller that requests the stop remains open, so a controller button cannot yet be assigned to this path.

A headless x32dbg test against the installed executable verified the stop instruction and vtable pointer in memory. A subsequent startup capture did not reach either movie breakpoint. The in-game stop caller and controller input remain unverified.
## Movie frame rendering

Render-side routine `005880c0` allocates two textures through the same Direct3D device used for draw submission and binds them to `MOVIE_MATERIAL` and `MOVIE_MATERIAL2`. The main frame path at `0055eba0` services texture lock and unlock requests for the selected slot. The movie worker switches slots as it copies decoded frames. The render path then selects the corresponding material and calls `00514e80`, which reaches quad builder `005f9bd0`. That builder supplies four vertices to `00619a40`, whose final indexed draw dispatch is at Direct3D device slot `+0x148` on this 32-bit build.

## Audio lifecycle

The movie player optionally constructs an eight-channel DirectSound output object at `00480130`. Its buffer descriptor sets a capacity of 3,200 PCM sample frames and a block alignment of 16 bytes. The constructor creates an event and worker thread, then uses a periodic 16 ms timer to signal the event. Worker `00468490` waits on that event and calls output vtable slot `+0x10`, which is `005f8dc0`.

The refill routine requests planar sample data through its callback, locks the DirectSound buffer, writes interleaved 16-bit samples and unlocks it. Its write position wraps at 3,200 frames. When the buffer is stopped and at least 800 sample frames are buffered, it calls the buffer's Play method with the loop flag. The six-channel routine at `0044e8f0` uses the same threshold. These are static playback paths. Runtime sound output and the gameplay music and effects routing remain open.
