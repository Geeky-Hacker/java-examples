package com.geekyhacker.slopsquatting;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class DependencyCheckerTest {

  private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-13T00:00:00Z"), ZoneOffset.UTC);

  private final Map<String, ArtifactInfo> repo = new HashMap<>();

  private final ArtifactRepository repository = (groupId, artifactId) ->
      Optional.ofNullable(repo.get(groupId + ":" + artifactId));

  private final DependencyChecker checker = new DependencyChecker(repository, Policy.defaults(), CLOCK);

  private List<Finding> check(Coordinate... deps) throws IOException {
    return checker.check(List.of(deps));
  }

  @Test
  void hallucinatedArtifactIsAnError() throws IOException {
    List<Finding> findings = check(new Coordinate("com.acme", "fast-json-utils", "1.0.0"));

    assertEquals(1, findings.size());
    assertEquals(Severity.ERROR, findings.get(0).severity());
    assertEquals("not found on Maven Central", findings.get(0).message());
  }

  @Test
  void nonExistentVersionIsAnError() throws IOException {
    repo.put("org.apache.commons:commons-lang3", new ArtifactInfo(
        List.of("3.17.0", "3.18.0", "3.19.0"), Instant.parse("2026-01-01T00:00:00Z")));

    List<Finding> findings = check(new Coordinate("org.apache.commons", "commons-lang3", "9.9.9"));

    assertEquals(1, findings.size());
    assertEquals(Severity.ERROR, findings.get(0).severity());
    assertTrue(findings.get(0).message().contains("9.9.9"));
  }

  @Test
  void brandNewPackageFromUnknownPublisherGetsTwoWarnings() throws IOException {
    repo.put("org.example:small-lib", new ArtifactInfo(
        List.of("0.1.0"), Instant.parse("2026-12-10T00:00:00Z")));

    List<Finding> findings = check(new Coordinate("org.example", "small-lib", "0.1.0"));

    assertEquals(2, findings.size());
    assertTrue(findings.stream().allMatch(f -> f.severity() == Severity.WARNING));
    assertTrue(findings.get(0).message().startsWith("looks brand new"));
    assertEquals("groupId is not in the trusted list", findings.get(1).message());
  }

  @Test
  void establishedArtifactFromTrustedNamespaceIsClean() throws IOException {
    repo.put("org.springframework:spring-core", new ArtifactInfo(
        List.of("6.2.0", "6.2.1", "6.2.2", "7.0.0"), Instant.parse("2026-12-01T00:00:00Z")));

    assertTrue(check(new Coordinate("org.springframework", "spring-core", "7.0.0")).isEmpty());
  }

  @Test
  void propertyVersionsAreNotCheckedButExistenceIs() throws IOException {
    repo.put("org.springframework:spring-core", new ArtifactInfo(
        List.of("6.2.0", "6.2.1", "6.2.2"), Instant.parse("2026-01-01T00:00:00Z")));

    assertTrue(check(new Coordinate("org.springframework", "spring-core", "${spring.version}")).isEmpty());
  }

  @Test
  void trustedPrefixMatchesOnNamespaceBoundaryOnly() {
    Policy policy = Policy.defaults();

    assertTrue(policy.isTrusted("org.apache.commons"));
    assertTrue(!policy.isTrusted("org.apachefake"));
    assertTrue(policy.withTrusted(List.of("# comment", "com.mycompany")).isTrusted("com.mycompany.libs"));
  }

  @Test
  void formatsReportWithSummary() {
    List<Finding> findings = List.of(
        new Finding(Severity.ERROR, new Coordinate("com.acme", "fast-json-utils", "1.0.0"),
            "not found on Maven Central"));

    assertEquals("[ERROR] com.acme:fast-json-utils:1.0.0\n  not found on Maven Central\n"
        + "1 error(s), 0 warning(s)\n", Main.format(findings));
  }
}
