# mcp-scoped-api-access

A small MCP server in plain Java that exposes an internal orders API to an AI agent through scoped tools (`orders:read`, `orders:write`), validates input and records an audit entry for every decision.
Run `mvn verify` for the tests, or `mvn compile exec:java -Dexec.mainClass=com.geekyhacker.mcp.HttpMcpServer` to start it on 127.0.0.1:8080/mcp (tokens: `reader-token`, `operator-token`).

# Related articles

- [Scoped access to an internal API with an MCP server in Java](https://www.geekyhacker.com/mcp-server-in-java-scoped-internal-api/)
