package com.geekyhacker.mcp;

public record Order(String id, String customer, OrderStatus status, long totalCents) {

    Order withStatus(OrderStatus newStatus) {
        return new Order(id, customer, newStatus, totalCents);
    }
}
