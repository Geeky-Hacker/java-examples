package com.geekyhacker.slopsquatting;

import java.io.IOException;
import java.io.InputStream;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

/** Parses the maven-metadata.xml file that Maven repositories publish per artifact. */
public final class MavenMetadata {

  private static final DateTimeFormatter LAST_UPDATED = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

  private MavenMetadata() {
  }

  public static ArtifactInfo parse(InputStream in) throws IOException {
    Element metadata = Xml.parse(in).getDocumentElement();
    Element versioning = Xml.child(metadata, "versioning");
    List<String> versions = new ArrayList<>();
    Element versionsElement = Xml.child(versioning, "versions");
    if (versionsElement != null) {
      for (Node node = versionsElement.getFirstChild(); node != null; node = node.getNextSibling()) {
        if (node instanceof Element element && element.getNodeName().equals("version")) {
          versions.add(element.getTextContent().trim());
        }
      }
    }
    String lastUpdated = Xml.text(versioning, "lastUpdated");
    if (lastUpdated == null) {
      throw new IOException("maven-metadata.xml has no lastUpdated element");
    }
    try {
      Instant instant = LocalDateTime.parse(lastUpdated, LAST_UPDATED).toInstant(ZoneOffset.UTC);
      return new ArtifactInfo(List.copyOf(versions), instant);
    } catch (DateTimeParseException e) {
      throw new IOException("Unexpected lastUpdated value: " + lastUpdated, e);
    }
  }
}
