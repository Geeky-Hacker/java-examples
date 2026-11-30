package com.geekyhacker.mcp;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.TreeMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Simulates the internal API: it needs an API key and is told who the request is on behalf of.
 */
public class OrdersApi {

    private final String apiKey;
    private final Map<String, Order> orders = new TreeMap<>();
    private final List<String> accessLog = new CopyOnWriteArrayList<>();

    public OrdersApi(String apiKey) {
        this.apiKey = apiKey;
        put(new Order("ORD-1001", "alice", OrderStatus.PENDING, 4_990));
        put(new Order("ORD-1002", "bob", OrderStatus.SHIPPED, 12_500));
        put(new Order("ORD-1003", "carol", OrderStatus.PENDING, 830));
    }

    private void put(Order order) {
        orders.put(order.id(), order);
    }

    public synchronized Optional<Order> find(String key, String onBehalfOf, String id) {
        checkKey(key);
        accessLog.add(onBehalfOf + " GET " + id);
        return Optional.ofNullable(orders.get(id));
    }

    public synchronized List<Order> list(String key, String onBehalfOf, OrderStatus status, int limit) {
        checkKey(key);
        accessLog.add(onBehalfOf + " LIST " + (status == null ? "ALL" : status));
        List<Order> result = new ArrayList<>();
        for (Order order : orders.values()) {
            if ((status == null || order.status() == status) && result.size() < limit) {
                result.add(order);
            }
        }
        return result;
    }

    public synchronized Order cancel(String key, String onBehalfOf, String id) {
        checkKey(key);
        accessLog.add(onBehalfOf + " CANCEL " + id);
        Order order = orders.get(id);
        if (order == null) {
            throw new NoSuchElementException("Order not found: " + id);
        }
        if (order.status() != OrderStatus.PENDING) {
            throw new IllegalArgumentException("Only pending orders can be cancelled");
        }
        Order cancelled = order.withStatus(OrderStatus.CANCELLED);
        orders.put(id, cancelled);
        return cancelled;
    }

    public List<String> accessLog() {
        return List.copyOf(accessLog);
    }

    private void checkKey(String key) {
        if (!apiKey.equals(key)) {
            throw new SecurityException("Invalid API key");
        }
    }
}
