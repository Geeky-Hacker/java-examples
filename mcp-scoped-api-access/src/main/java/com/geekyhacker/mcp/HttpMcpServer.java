package com.geekyhacker.mcp;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Set;

/**
 * Exposes the MCP server on 127.0.0.1:8080/mcp using the JDK built-in HTTP server.
 */
public final class HttpMcpServer {

    private HttpMcpServer() {
    }

    public static void main(String[] args) throws Exception {
        OrdersApi api = new OrdersApi("internal-api-key-never-shown-to-the-agent");
        TokenStore tokens = new TokenStore(Map.of(
                "reader-token", new Caller("support-bot", Set.of("orders:read")),
                "operator-token", new Caller("ops-agent", Set.of("orders:read", "orders:write"))));
        McpServer server = new McpServer(tokens, new AuditLog(),
                OrderTools.create(api, "internal-api-key-never-shown-to-the-agent"));

        HttpServer http = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 8080), 0);
        http.createContext("/mcp", exchange -> {
            try (exchange) {
                if (!"POST".equals(exchange.getRequestMethod())) {
                    exchange.sendResponseHeaders(405, -1);
                    return;
                }
                String body = new String(exchange.getRequestBody().readNBytes(65_536), StandardCharsets.UTF_8);
                McpServer.HttpResult result = server.handle(
                        exchange.getRequestHeaders().getFirst("Authorization"), body);
                if (result.body().isEmpty()) {
                    exchange.sendResponseHeaders(result.status(), -1);
                    return;
                }
                byte[] bytes = result.body().getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().add("Content-Type", "application/json");
                exchange.sendResponseHeaders(result.status(), bytes.length);
                exchange.getResponseBody().write(bytes);
            } catch (IOException e) {
                System.getLogger("mcp").log(System.Logger.Level.WARNING, "request failed", e);
            }
        });
        http.start();
        System.out.println("MCP server listening on http://127.0.0.1:8080/mcp");
    }
}
