# quarkus-ambiguous-path-audit

A small, dependency-free checker that applies the ambiguous path rules described in Quarkus pull request #59371 (dot segments, backslash, NUL, %2F with matrix parameters) to request paths from your access logs. It is an audit aid, not a security control.

Run with `mvn verify`, or pipe paths into the checker: `mvn -q compile exec:java -Dexec.mainClass=com.geekyhacker.quarkuspaths.PathAmbiguityChecker < paths.txt`.

# Related articles

- [Quarkus ambiguous request paths rejected in 3.33.5.1 and 3.40.2.1](https://www.geekyhacker.com/quarkus-ambiguous-request-paths/)
