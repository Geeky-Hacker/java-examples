# jvm-memory-agent-diagnostics

Parses a GC log, an NMT report and a class histogram, and exposes them as LangChain4j tools to a memory troubleshooting agent. `LeakyApp` produces the artifacts.
Run `mvn verify` (tests use a fake ChatModel, no API key needed). To generate real artifacts, see the commands in the post.

# Related articles

- [Diagnosing JVM memory problems with a LangChain4j agent](https://www.geekyhacker.com/diagnosing-jvm-memory-problems-langchain4j-agent/)
