# Enhanced HotSwap

Redefines a class in a running JVM over JDI, on a standard JDK and on JetBrains Runtime with `-XX:+AllowEnhancedClassRedefinition`.
Run `mvn verify` (use JBR as `JAVA_HOME` to also run the enhanced redefinition test), then start `com.geekyhacker.hotswap.App` with the JDWP agent and reload `versions/v2` or `versions/v3` with `Reloader`.

# Related articles

- [Enhanced HotSwap in Java: add fields and methods without a restart](https://www.geekyhacker.com/enhanced-hotswap-java-add-fields-methods/)
