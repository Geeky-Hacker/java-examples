package com.geekyhacker.slopsquatting;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

public final class PomReader {

  private PomReader() {
  }

  public static List<Coordinate> read(Path pom) throws IOException {
    try (InputStream in = Files.newInputStream(pom)) {
      return read(in);
    }
  }

  public static List<Coordinate> read(InputStream in) throws IOException {
    Element project = Xml.parse(in).getDocumentElement();
    List<Coordinate> result = new ArrayList<>();
    collect(Xml.child(project, "dependencies"), result);
    collect(Xml.child(Xml.child(project, "dependencyManagement"), "dependencies"), result);
    return result;
  }

  private static void collect(Element dependencies, List<Coordinate> result) {
    if (dependencies == null) {
      return;
    }
    for (Node node = dependencies.getFirstChild(); node != null; node = node.getNextSibling()) {
      if (node instanceof Element dependency && dependency.getNodeName().equals("dependency")) {
        String groupId = Xml.text(dependency, "groupId");
        String artifactId = Xml.text(dependency, "artifactId");
        if (groupId != null && artifactId != null) {
          result.add(new Coordinate(groupId, artifactId, Xml.text(dependency, "version")));
        }
      }
    }
  }
}
