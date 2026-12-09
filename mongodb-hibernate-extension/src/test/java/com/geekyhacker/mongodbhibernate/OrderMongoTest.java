package com.geekyhacker.mongodbhibernate;

import jakarta.persistence.OptimisticLockException;
import org.bson.types.ObjectId;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Needs a MongoDB replica set. Skipped unless MONGODB_URI is set.
 */
@EnabledIfEnvironmentVariable(named = "MONGODB_URI", matches = ".+")
class OrderMongoTest {

    private static SessionFactory sessionFactory;
    private static OrderRepository repository;

    @BeforeAll
    static void setUp() {
        sessionFactory = OrderRepository.buildSessionFactory(System.getenv("MONGODB_URI"));
        repository = new OrderRepository(sessionFactory);
    }

    @AfterAll
    static void tearDown() {
        if (sessionFactory != null) {
            sessionFactory.close();
        }
    }

    @Test
    void hqlJoinReturnsItemsOrderedByProduct() {
        String customer = "join-" + System.nanoTime();
        Order order = new Order(customer);
        order.addItem(new OrderItem("mouse"));
        order.addItem(new OrderItem("keyboard"));
        repository.save(order);

        List<OrderReturned> result = repository.findByCustomer(customer);

        assertEquals(List.of(new OrderReturned(customer, "keyboard"),
                new OrderReturned(customer, "mouse")), result);
    }

    @Test
    void secondConcurrentUpdateFailsWithOptimisticLockException() {
        Order order = new Order("lock-" + System.nanoTime());
        order.addItem(new OrderItem("monitor"));
        ObjectId id = repository.save(order);

        try (Session first = sessionFactory.openSession();
             Session second = sessionFactory.openSession()) {
            Transaction tx1 = first.beginTransaction();
            Transaction tx2 = second.beginTransaction();

            first.find(Order.class, id).setCustomer("first");
            second.find(Order.class, id).setCustomer("second");

            tx1.commit();
            assertThrows(OptimisticLockException.class, tx2::commit);
        }
    }
}
