# vector-api-simd-benchmark

Scalar and Java Vector API versions of four array loops (scale and add, int sum, float sum, float dot product), a JUnit test proving they agree, and a JMH benchmark comparing them.

Run the tests with `mvn verify`. Run the benchmark with `mvn -q verify dependency:copy-dependencies` followed by `java --add-modules jdk.incubator.vector -cp "target/classes:target/dependency/*" org.openjdk.jmh.Main SimdBenchmark`.

# Related articles

- [Java Vector API vs auto-vectorization: a JMH benchmark](https://www.geekyhacker.com/java-vector-api-auto-vectorization-jmh/)
