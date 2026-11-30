package com.geekyhacker.mcp;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class McpServerTest {

    private static final String API_KEY = "secret-key";

    private final ObjectMapper mapper = new ObjectMapper();
    private OrdersApi api;
    private AuditLog audit;
    private McpServer server;

    @BeforeEach
    void setUp() throws Exception {
        api = new OrdersApi(API_KEY);
        audit = new AuditLog();
        TokenStore tokens = new TokenStore(Map.of(
                "reader-token", new Caller("support-bot", Set.of("orders:read")),
                "operator-token", new Caller("ops-agent", Set.of("orders:read", "orders:write"))));
        server = new McpServer(tokens, audit, OrderTools.create(api, API_KEY));
    }

    private String call(String tool, String arguments) {
        return "{\"jsonrpc\":\"2.0\",\"id\":1,\"method\":\"tools/call\",\"params\":{\"name\":\""
                + tool + "\",\"arguments\":" + arguments + "}}";
    }

    private JsonNode parse(McpServer.HttpResult result) throws Exception {
        return mapper.readTree(result.body());
    }

    @Test
    void rejectsRequestsWithoutValidToken() {
        McpServer.HttpResult result = server.handle(null,
                "{\"jsonrpc\":\"2.0\",\"id\":1,\"method\":\"tools/list\"}");

        assertEquals(401, result.status());
        assertTrue(api.accessLog().isEmpty());
    }

    @Test
    void listsOnlyToolsWithinCallerScopes() throws Exception {
        String listRequest = "{\"jsonrpc\":\"2.0\",\"id\":1,\"method\":\"tools/list\"}";

        JsonNode reader = parse(server.handle("Bearer reader-token", listRequest));
        JsonNode operator = parse(server.handle("Bearer operator-token", listRequest));

        assertEquals(2, reader.path("result").path("tools").size());
        assertEquals(3, operator.path("result").path("tools").size());
    }

    @Test
    void readerCanFetchOrderAndCallIsAudited() throws Exception {
        JsonNode response = parse(server.handle("Bearer reader-token",
                call("get_order", "{\"id\":\"ORD-1001\"}")));

        assertEquals(false, response.path("result").path("isError").asBoolean());
        assertTrue(response.path("result").path("content").get(0).path("text").asText().contains("ORD-1001"));
        assertTrue(api.accessLog().contains("support-bot GET ORD-1001"));
        assertTrue(audit.entries().stream()
                .anyMatch(e -> e.subject().equals("support-bot") && e.decision().equals("ALLOW")
                        && e.tool().equals("get_order")));
    }

    @Test
    void readerCannotCancelOrders() throws Exception {
        JsonNode response = parse(server.handle("Bearer reader-token",
                call("cancel_order", "{\"id\":\"ORD-1001\"}")));

        assertEquals(-32602, response.path("error").path("code").asInt());
        assertEquals(OrderStatus.PENDING, api.find(API_KEY, "test", "ORD-1001").orElseThrow().status());
        assertTrue(audit.entries().stream()
                .anyMatch(e -> e.decision().equals("DENY") && e.detail().equals("missing scope orders:write")));
    }

    @Test
    void pathTraversalStyleIdNeverReachesTheApi() throws Exception {
        JsonNode response = parse(server.handle("Bearer reader-token",
                call("get_order", "{\"id\":\"../admin\"}")));

        assertEquals(true, response.path("result").path("isError").asBoolean());
        assertTrue(api.accessLog().isEmpty());
    }

    @Test
    void operatorCancelsPendingOrderOnlyOnce() throws Exception {
        JsonNode first = parse(server.handle("Bearer operator-token",
                call("cancel_order", "{\"id\":\"ORD-1003\"}")));
        JsonNode second = parse(server.handle("Bearer operator-token",
                call("cancel_order", "{\"id\":\"ORD-1003\"}")));

        assertEquals(false, first.path("result").path("isError").asBoolean());
        assertEquals(true, second.path("result").path("isError").asBoolean());
        assertEquals(OrderStatus.CANCELLED, api.find(API_KEY, "test", "ORD-1003").orElseThrow().status());
    }

    @Test
    void listOrdersRejectsOutOfRangeLimit() throws Exception {
        JsonNode response = parse(server.handle("Bearer reader-token",
                call("list_orders", "{\"limit\":1000}")));

        assertEquals(true, response.path("result").path("isError").asBoolean());
    }

    @Test
    void internalApiRejectsWrongKey() {
        assertThrows(SecurityException.class, () -> api.find("wrong", "someone", "ORD-1001"));
    }
}
