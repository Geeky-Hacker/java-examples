# gradle-build-audit

A small dependency-free Java 21 tool that audits a Gradle project against the advisories fixed in Gradle 9.9.4 and 8.14.9: wrapper version, wrapper checksum, daemon registry property, SFTP repositories, `includeModule`, dynamic version catalogs and dependency verification.

Run the tests with `mvn verify`, or audit a project with `mvn -q package && java -cp target/classes com.geekyhacker.gradleaudit.AuditMain /path/to/project`.

# Related articles

- [Gradle security advisories: audit your build and upgrade](https://www.geekyhacker.com/gradle-security-advisories-audit-upgrade/)
