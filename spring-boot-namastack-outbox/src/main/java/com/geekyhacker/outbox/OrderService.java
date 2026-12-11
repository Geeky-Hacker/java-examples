package com.geekyhacker.outbox;

import io.namastack.outbox.Outbox;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private final JdbcTemplate jdbc;
    private final Outbox outbox;

    public OrderService(JdbcTemplate jdbc, Outbox outbox) {
        this.jdbc = jdbc;
        this.outbox = outbox;
    }

    @Transactional
    public UUID placeOrder(String sku) {
        UUID orderId = UUID.randomUUID();
        jdbc.update("insert into orders (id, sku) values (?, ?)", orderId, sku);
        outbox.schedule(new OrderPlaced(orderId, sku), orderKey(orderId));
        return orderId;
    }

    @Transactional
    public void cancelOrder(UUID orderId) {
        int updated = jdbc.update(
                "update orders set status = 'CANCELLED' where id = ? and status = 'PLACED'", orderId);
        if (updated == 0) {
            throw new IllegalStateException("Order " + orderId + " is not open");
        }
        outbox.schedule(new OrderCancelled(orderId), orderKey(orderId));
    }

    private String orderKey(UUID orderId) {
        return "order-" + orderId;
    }
}
