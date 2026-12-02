# ffmpeg-java-process-wrapper

Shows a safe way to drive FFmpeg from Java with ProcessBuilder: stderr deadlock reproduction and fix, ffprobe JSON mapped to records, progress parsing and graceful cancellation.
The tests use small Java child processes, so FFmpeg does not need to be installed. Run it with `mvn verify` on JDK 21 or newer.

# Related articles

- [Driving FFmpeg from Java without the stderr deadlock](https://www.geekyhacker.com/ffmpeg-from-java-processbuilder-stderr-deadlock/)
