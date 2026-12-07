# JDK 28 feature probe

Checks with reflection which JDK 28 APIs (PEM, structured concurrency, lazy constants, value objects, JSON, Vector API) exist in the running JDK.
Run it with `mvn verify`, then `java -cp target/classes com.geekyhacker.jdk28.FeatureProbe` (add `--add-modules jdk.incubator.json,jdk.incubator.vector` to include the incubators).

# Related articles

- [JDK 28 features: everything in the frozen feature set](https://www.geekyhacker.com/jdk-28-features-frozen-feature-set/)
