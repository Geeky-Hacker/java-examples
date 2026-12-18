package com.geekyhacker.slopsquatting;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;

class PomReaderTest {

  private static ByteArrayInputStream stream(String xml) {
    return new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));
  }

  @Test
  void readsDependenciesAndManagedDependenciesButNotPlugins() throws IOException {
    String pom = """
        <project xmlns="http://maven.apache.org/POM/4.0.0">
          <dependencyManagement>
            <dependencies>
              <dependency><groupId>org.slf4j</groupId><artifactId>slf4j-api</artifactId><version>2.0.17</version></dependency>
            </dependencies>
          </dependencyManagement>
          <dependencies>
            <dependency><groupId>com.acme</groupId><artifactId>fast-json-utils</artifactId><version>1.0.0</version></dependency>
            <dependency><groupId>org.apache.commons</groupId><artifactId>commons-lang3</artifactId></dependency>
          </dependencies>
          <build>
            <plugins>
              <plugin><groupId>org.example</groupId><artifactId>some-plugin</artifactId></plugin>
            </plugins>
          </build>
        </project>
        """;

    List<Coordinate> result = PomReader.read(stream(pom));

    assertEquals(List.of(
        new Coordinate("com.acme", "fast-json-utils", "1.0.0"),
        new Coordinate("org.apache.commons", "commons-lang3", null),
        new Coordinate("org.slf4j", "slf4j-api", "2.0.17")), result);
  }

  @Test
  void rejectsDoctypeDeclarations() {
    String pom = """
        <?xml version="1.0"?>
        <!DOCTYPE project [<!ENTITY xxe SYSTEM "file:///etc/passwd">]>
        <project><dependencies/></project>
        """;

    assertThrows(IOException.class, () -> PomReader.read(stream(pom)));
  }
}
