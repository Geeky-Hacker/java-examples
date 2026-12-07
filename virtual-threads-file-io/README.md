# virtual-threads-file-io

Shows how file reads on virtual threads hold a carrier thread, and the hand-off pattern (virtual thread parks on a future, a bounded pool does the blocking read) that io_uring based readers also use. Plain JDK only, no native code.

Run the tests with `mvn verify`, or the toy comparison with `java -cp target/classes com.geekyhacker.virtualthreads.ReadBenchmark <file>`.

# Related articles

- [Virtual threads file I/O pinning and io_uring in Java](https://www.geekyhacker.com/virtual-threads-file-io-pinning-io-uring-java/)
