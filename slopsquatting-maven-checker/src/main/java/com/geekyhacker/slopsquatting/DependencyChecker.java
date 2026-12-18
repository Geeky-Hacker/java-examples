package com.geekyhacker.slopsquatting;

import java.io.IOException;
import java.time.Clock;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class DependencyChecker {

  private final ArtifactRepository repository;
  private final Policy policy;
  private final Clock clock;

  public DependencyChecker(ArtifactRepository repository, Policy policy, Clock clock) {
    this.repository = repository;
    this.policy = policy;
    this.clock = clock;
  }

  public List<Finding> check(List<Coordinate> dependencies) throws IOException {
    List<Finding> findings = new ArrayList<>();
    Map<String, Optional<ArtifactInfo>> cache = new HashMap<>();
    for (Coordinate dep : dependencies) {
      if (dep.groupId().contains("${") || dep.artifactId().contains("${")) {
        continue;
      }
      Optional<ArtifactInfo> info = cache.get(dep.key());
      if (info == null) {
        info = repository.lookup(dep.groupId(), dep.artifactId());
        cache.put(dep.key(), info);
      }
      if (info.isEmpty()) {
        findings.add(new Finding(Severity.ERROR, dep, "not found on Maven Central"));
        continue;
      }
      ArtifactInfo artifact = info.get();
      if (hasFixedVersion(dep) && !artifact.versions().contains(dep.version())) {
        findings.add(new Finding(Severity.ERROR, dep, "version " + dep.version() + " does not exist"));
      }
      boolean few = artifact.versions().size() < policy.minReleases();
      boolean recent = artifact.lastUpdated().isAfter(clock.instant().minus(policy.newPackageWindow()));
      if (few && recent) {
        findings.add(new Finding(Severity.WARNING, dep, "looks brand new: "
            + artifact.versions().size() + " release(s), last updated " + artifact.lastUpdated()));
      } else if (few) {
        findings.add(new Finding(Severity.WARNING, dep,
            "only " + artifact.versions().size() + " release(s)"));
      }
      if (!policy.isTrusted(dep.groupId())) {
        findings.add(new Finding(Severity.WARNING, dep, "groupId is not in the trusted list"));
      }
    }
    return findings;
  }

  private static boolean hasFixedVersion(Coordinate dep) {
    String version = dep.version();
    return version != null && !version.contains("${")
        && !version.startsWith("[") && !version.startsWith("(");
  }
}
