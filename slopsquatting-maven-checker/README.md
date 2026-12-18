# slopsquatting-maven-checker

A small checker that reads the dependencies of a `pom.xml` and validates them against Maven Central metadata (existence, version, age, publisher allowlist).
Run `mvn verify` for the tests, or `mvn -q package && java -cp target/classes com.geekyhacker.slopsquatting.Main pom.xml [trusted-groups.txt]`. The exit code is 1 on errors.

# Related articles

- [Catching slopsquatting in Maven before it reaches your pom.xml](https://www.geekyhacker.com/catching-slopsquatting-in-maven-before-pom-xml/)
