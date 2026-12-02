# JDK AOT cache portable Docker

Shows how to pick the JDK 25 AOT cache assembly flags (adapter caching off) per JDK version and how to render a multi-stage Dockerfile that uses them.
Run `mvn verify` to execute the tests, or `mvn compile exec:java -Dexec.mainClass=com.geekyhacker.aotcache.Main` to print the Dockerfile for the current JDK.

# Related articles

- [Building a portable JDK 25 AOT cache for multi-arch Docker](https://www.geekyhacker.com/portable-jdk-25-aot-cache-multi-arch-docker/)
