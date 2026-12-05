# Spring AI Session API migration

Migrates a small chat service from the deprecated `ChatMemory` to the Spring AI 2.1 Session API (append-only event log, compaction, copying old conversations).
Run it with `mvn verify`. The tests use a fake `ChatModel` and the in-memory session repository, so no API key or network is needed.

# Related articles

- [Migrating from ChatMemory to the Spring AI Session API](https://www.geekyhacker.com/chatmemory-to-spring-ai-session-api/)
