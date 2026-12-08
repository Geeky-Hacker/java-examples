# virtual-threads-io-uring-reads

Shows blocking `FileChannel` reads versus a poller-thread hand-off for virtual threads, the structure used by io_uring based readers. It does not call io_uring itself.
Run the tests with `mvn verify`, or the timing demo with `mvn compile exec:java -Dexec.mainClass=com.geekyhacker.virtualthreads.ReadLoad`.

# Related articles

- [Virtual threads file I/O: reading files with io_uring from Java](https://www.geekyhacker.com/virtual-threads-file-io-io-uring-java/)
