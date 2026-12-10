# ffm-native-call

Calls `strlen` and `qsort` (with a Java comparator as upcall) from libc using the Foreign Function and Memory API, and tests its bounds and lifetime checks.
Run it with `mvn verify` on JDK 21 or newer (JDK 21 uses `--enable-preview`, added by the pom automatically).

# Related articles

- [FFM API vs JNI vs jextract: calling a native library from Java](https://www.geekyhacker.com/ffm-api-vs-jni-vs-jextract-native-library-java/)
