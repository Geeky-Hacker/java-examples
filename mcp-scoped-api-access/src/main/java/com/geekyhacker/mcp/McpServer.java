package com.geekyhacker.mcp;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * A minimal MCP server (JSON-RPC over HTTP) that supports initialize, ping,
 * tools/list and tools/call, with a scope check and an audit entry per request.
 */
public class McpServer {

    public record HttpResult(int status, String body) {
    }

    private static final String PROTOCOL_VERSION = "2025-06-18";

    private final ObjectMapper mapper = new ObjectMapper();
    private final TokenStore tokens;
    private final AuditLog audit;
    private final Map<String, Tool> tools = new LinkedHashMap<>();

    public McpServer(TokenStore tokens, AuditLog audit, List<Tool> toolList) {
        this.tokens = tokens;
        this.audit = audit;
        toolList.forEach(tool -> tools.put(tool.name(), tool));
    }

    public HttpResult handle(String authorization, String body) {
        Optional<Caller> authenticated = tokens.authenticate(authorization);
        if (authenticated.isEmpty()) {
            audit.record("anonymous", "-", "-", "DENY", "missing or invalid token");
            return json(401, errorNode(null, -32001, "Unauthorized"));
        }
        Caller caller = authenticated.get();

        JsonNode request;
        try {
            request = mapper.readTree(body);
        } catch (JsonProcessingException e) {
            return json(200, errorNode(null, -32700, "Parse error"));
        }
        if (request == null || !request.isObject()) {
            return json(200, errorNode(null, -32600, "Invalid request"));
        }

        JsonNode id = request.get("id");
        if (id == null) {
            // Notification: no response expected.
            return new HttpResult(202, "");
        }

        String method = request.path("method").asText("");
        return switch (method) {
            case "initialize" -> {
                audit.record(caller.subject(), method, "-", "ALLOW", "");
                yield json(200, resultNode(id, initializeResult()));
            }
            case "ping" -> json(200, resultNode(id, mapper.createObjectNode()));
            case "tools/list" -> {
                audit.record(caller.subject(), method, "-", "ALLOW", "");
                yield json(200, resultNode(id, listResult(caller)));
            }
            case "tools/call" -> json(200, callTool(caller, id, request.path("params")));
            default -> {
                audit.record(caller.subject(), method, "-", "DENY", "method not allowed");
                yield json(200, errorNode(id, -32601, "Method not found"));
            }
        };
    }

    private ObjectNode initializeResult() {
        ObjectNode result = mapper.createObjectNode();
        result.put("protocolVersion", PROTOCOL_VERSION);
        result.putObject("capabilities").putObject("tools").put("listChanged", false);
        ObjectNode info = result.putObject("serverInfo");
        info.put("name", "scoped-orders");
        info.put("version", "1.0.0");
        return result;
    }

    private ObjectNode listResult(Caller caller) {
        ObjectNode result = mapper.createObjectNode();
        ArrayNode list = result.putArray("tools");
        for (Tool tool : tools.values()) {
            if (caller.hasScope(tool.requiredScope())) {
                ObjectNode node = list.addObject();
                node.put("name", tool.name());
                node.put("description", tool.description());
                node.set("inputSchema", tool.inputSchema());
            }
        }
        return result;
    }

    private ObjectNode callTool(Caller caller, JsonNode id, JsonNode params) {
        String method = "tools/call";
        String name = params.path("name").asText("");
        JsonNode arguments = params.path("arguments");
        Tool tool = tools.get(name);

        if (tool == null || !caller.hasScope(tool.requiredScope())) {
            String reason = tool == null ? "unknown tool" : "missing scope " + tool.requiredScope();
            audit.record(caller.subject(), method, name, "DENY", reason);
            return errorNode(id, -32602, "Unknown tool: " + name);
        }

        try {
            String text = tool.handler().call(caller, arguments);
            audit.record(caller.subject(), method, name, "ALLOW", arguments.toString());
            return resultNode(id, toolResult(text, false));
        } catch (IllegalArgumentException | java.util.NoSuchElementException e) {
            audit.record(caller.subject(), method, name, "ERROR", e.getMessage());
            return resultNode(id, toolResult(e.getMessage(), true));
        } catch (Exception e) {
            audit.record(caller.subject(), method, name, "ERROR", e.getClass().getSimpleName());
            return resultNode(id, toolResult("Internal error", true));
        }
    }

    private ObjectNode toolResult(String text, boolean isError) {
        ObjectNode result = mapper.createObjectNode();
        ArrayNode content = result.putArray("content");
        content.addObject().put("type", "text").put("text", text);
        result.put("isError", isError);
        return result;
    }

    private ObjectNode resultNode(JsonNode id, ObjectNode result) {
        ObjectNode response = mapper.createObjectNode();
        response.put("jsonrpc", "2.0");
        response.set("id", id);
        response.set("result", result);
        return response;
    }

    private ObjectNode errorNode(JsonNode id, int code, String message) {
        ObjectNode response = mapper.createObjectNode();
        response.put("jsonrpc", "2.0");
        if (id == null) {
            response.putNull("id");
        } else {
            response.set("id", id);
        }
        ObjectNode error = response.putObject("error");
        error.put("code", code);
        error.put("message", message);
        return response;
    }

    private HttpResult json(int status, ObjectNode node) {
        try {
            return new HttpResult(status, mapper.writeValueAsString(node));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(e);
        }
    }
}
