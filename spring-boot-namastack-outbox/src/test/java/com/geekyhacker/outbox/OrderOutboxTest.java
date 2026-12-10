package com.geekyhacker.outbox;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.awaitility.Awaitility.await;

import io.namastack.outbox.Outbox;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@SpringBootTest
class OrderOutboxTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private Outbox outbox;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Test
    void placedOrderGetsReadyShipment() {
        UUID orderId = orderService.placeOrder("BOOK-1");

        await().atMost(Duration.ofSeconds(30)).untilAsserted(() ->
                assertThat(shipmentStatus(orderId)).isEqualTo("READY"));
    }

    @Test
    void placedThenCancelledOrderEndsWithCancelledShipment() {
        UUID orderId = orderService.placeOrder("BOOK-2");
        orderService.cancelOrder(orderId);

        await().atMost(Duration.ofSeconds(30)).untilAsserted(() ->
                assertThat(shipmentStatus(orderId)).isEqualTo("CANCELLED"));
    }

    @Test
    void rolledBackTransactionLeavesNoOrderAndNoOutboxRecord() {
        UUID orderId = UUID.randomUUID();
        Integer before = jdbc.queryForObject("select count(*) from outbox_record", Integer.class);

        TransactionTemplate tx = new TransactionTemplate(transactionManager);
        assertThatThrownBy(() -> tx.executeWithoutResult(status -> {
            jdbc.update("insert into orders (id, sku) values (?, ?)", orderId, "BOOK-3");
            outbox.schedule(new OrderPlaced(orderId, "BOOK-3"), "order-" + orderId);
            throw new IllegalStateException("boom");
        })).isInstanceOf(IllegalStateException.class);

        Integer orders = jdbc.queryForObject("select count(*) from orders where id = ?", Integer.class, orderId);
        Integer after = jdbc.queryForObject("select count(*) from outbox_record", Integer.class);
        assertThat(orders).isZero();
        assertThat(after).isEqualTo(before);
    }

    private String shipmentStatus(UUID orderId) {
        List<String> rows = jdbc.queryForList(
                "select status from shipments where order_id = ?", String.class, orderId);
        return rows.isEmpty() ? null : rows.get(0);
    }
}
