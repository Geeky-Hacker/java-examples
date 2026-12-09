package com.geekyhacker.mongodbhibernate;

import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Version;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MappingTest {

    @Test
    void orderHasVersionFieldForOptimisticLocking() throws Exception {
        var field = Order.class.getDeclaredField("version");

        assertNotNull(field.getAnnotation(Version.class));
        assertEquals(Long.class, field.getType());
    }

    @Test
    void orderOwnsItemsThroughMappedBy() throws Exception {
        var field = Order.class.getDeclaredField("items");

        assertEquals("order", field.getAnnotation(OneToMany.class).mappedBy());
    }

    @Test
    void bothEntitiesHaveAnId() throws Exception {
        assertNotNull(Order.class.getDeclaredField("id").getAnnotation(Id.class));
        assertNotNull(OrderItem.class.getDeclaredField("id").getAnnotation(Id.class));
    }

    @Test
    void addItemLinksBothSides() {
        Order order = new Order("alice");
        OrderItem item = new OrderItem("keyboard");

        order.addItem(item);

        assertTrue(order.getItems().contains(item));
        assertEquals(order, item.getOrder());
    }
}
