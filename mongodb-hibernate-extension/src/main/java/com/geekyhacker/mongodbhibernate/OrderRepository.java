package com.geekyhacker.mongodbhibernate;

import org.bson.types.ObjectId;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

import java.util.List;

public class OrderRepository {

    private final SessionFactory sessionFactory;

    public OrderRepository(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public static SessionFactory buildSessionFactory(String mongoUri) {
        return new Configuration()
                .setProperty("jakarta.persistence.jdbc.url", mongoUri)
                .setProperty("com.mongodb.hibernate.semantics.nulls", "MQL")
                .addAnnotatedClass(Order.class)
                .addAnnotatedClass(OrderItem.class)
                .buildSessionFactory();
    }

    public ObjectId save(Order order) {
        try (Session session = sessionFactory.openSession()) {
            Transaction tx = session.beginTransaction();
            session.persist(order);
            for (OrderItem item : order.getItems()) {
                session.persist(item);
            }
            tx.commit();
            return order.getId();
        }
    }

    public List<OrderReturned> findByCustomer(String customer) {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("""
                            select o.customer, item.product
                            from Order o
                            join o.items item
                            where o.customer = :customer
                            order by item.product asc
                            """, OrderReturned.class)
                    .setParameter("customer", customer)
                    .getResultList();
        }
    }

    public List<Order> findAllWithItems() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("select o from Order o join fetch o.items", Order.class)
                    .getResultList();
        }
    }

    public void rename(ObjectId id, String customer) {
        try (Session session = sessionFactory.openSession()) {
            Transaction tx = session.beginTransaction();
            session.find(Order.class, id).setCustomer(customer);
            tx.commit();
        }
    }
}
