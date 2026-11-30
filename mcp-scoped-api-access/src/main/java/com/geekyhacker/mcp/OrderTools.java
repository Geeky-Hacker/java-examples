package com.geekyhacker.mcp;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public final class OrderTools {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final Pattern ORDER_ID = Pattern.compile("^ORD-[0-9]{1,8}$");

    private OrderTools() {
    }

    public static List<Tool> create(OrdersApi api, String apiKey) throws JsonProcessingException {
        JsonNode idSchema = MAPPER.readTree("""
                {"type":"object",
                 "properties":{"id":{"type":"string","pattern":"^ORD-[0-9]{1,8}$"}},
                 "required":["id"]}
                """);
        JsonNode listSchema = MAPPER.readTree("""
                {"type":"object",
                 "properties":{
                   "status":{"type":"string","enum":["pending","shipped","cancelled"]},
                   "limit":{"type":"integer","minimum":1,"maximum":50}}}
                """);

        return List.of(
                new Tool("get_order", "Fetch one order by id", "orders:read", idSchema,
                        (caller, args) -> {
                            String id = requireOrderId(args);
                            Order order = api.find(apiKey, caller.subject(), id)
                                    .orElseThrow(() -> new IllegalArgumentException("Order not found: " + id));
                            return json(order);
                        }),
                new Tool("list_orders", "List orders, optionally filtered by status", "orders:read", listSchema,
                        (caller, args) -> {
                            OrderStatus status = parseStatus(args);
                            int limit = parseLimit(args);
                            return json(api.list(apiKey, caller.subject(), status, limit));
                        }),
                new Tool("cancel_order", "Cancel a pending order", "orders:write", idSchema,
                        (caller, args) -> json(api.cancel(apiKey, caller.subject(), requireOrderId(args)))));
    }

    static String requireOrderId(JsonNode args) {
        String id = args.path("id").asText("");
        if (!ORDER_ID.matcher(id).matches()) {
            throw new IllegalArgumentException("id must look like ORD-1001");
        }
        return id;
    }

    private static OrderStatus parseStatus(JsonNode args) {
        JsonNode node = args.get("status");
        if (node == null || node.isNull()) {
            return null;
        }
        try {
            return OrderStatus.valueOf(node.asText().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("status must be one of pending, shipped, cancelled");
        }
    }

    private static int parseLimit(JsonNode args) {
        JsonNode node = args.get("limit");
        if (node == null || node.isNull()) {
            return 10;
        }
        if (!node.isInt() || node.asInt() < 1 || node.asInt() > 50) {
            throw new IllegalArgumentException("limit must be an integer between 1 and 50");
        }
        return node.asInt();
    }

    private static String json(Object value) throws JsonProcessingException {
        return MAPPER.writeValueAsString(value);
    }
}
