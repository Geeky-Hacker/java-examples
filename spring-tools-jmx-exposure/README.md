# spring-tools-jmx-exposure

A small checker that flags JVM arguments exposing a remote JMX port without authentication (context: CVE-2026-123885 in Spring Tools live information mode), plus a loopback test showing what an unauthenticated JMX client can reach.
Run it with `mvn verify`, or start the jar with your own `-Dcom.sun.management.jmxremote.*` arguments to see the report.

# Related articles

- [Spring Tools CVE-2026-123885: JMX remote code execution fix](https://www.geekyhacker.com/spring-tools-cve-2026-123885-jmx-rce/)
