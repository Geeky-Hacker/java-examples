package com.geekyhacker.mcp;

import com.fasterxml.jackson.databind.JsonNode;

public record Tool(String name, String description, String requiredScope,
                   JsonNode inputSchema, ToolHandler handler) {

    @FunctionalInterface
    public interface ToolHandler {
        String call(Caller caller, JsonNode arguments) throws Exception;
    }
}
