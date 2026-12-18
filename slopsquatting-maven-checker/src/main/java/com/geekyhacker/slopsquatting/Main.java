package com.geekyhacker.slopsquatting;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.List;

public final class Main {

  private Main() {
  }

  public static void main(String[] args) throws IOException {
    if (args.length < 1) {
      System.err.println("Usage: Main <pom.xml> [trusted-groups.txt]");
      System.exit(2);
    }
    Policy policy = Policy.defaults();
    if (args.length > 1) {
      policy = policy.withTrusted(Files.readAllLines(Path.of(args[1])));
    }
    List<Coordinate> dependencies = PomReader.read(Path.of(args[0]));
    List<Finding> findings = new DependencyChecker(new MavenCentralClient(), policy, Clock.systemUTC())
        .check(dependencies);
    System.out.print(format(findings));
    boolean failed = findings.stream().anyMatch(f -> f.severity() == Severity.ERROR);
    System.exit(failed ? 1 : 0);
  }

  static String format(List<Finding> findings) {
    StringBuilder out = new StringBuilder();
    for (Finding finding : findings) {
      out.append('[').append(finding.severity()).append("] ").append(finding.coordinate()).append('\n')
          .append("  ").append(finding.message()).append('\n');
    }
    long errors = findings.stream().filter(f -> f.severity() == Severity.ERROR).count();
    long warnings = findings.size() - errors;
    out.append(errors).append(" error(s), ").append(warnings).append(" warning(s)\n");
    return out.toString();
  }
}
