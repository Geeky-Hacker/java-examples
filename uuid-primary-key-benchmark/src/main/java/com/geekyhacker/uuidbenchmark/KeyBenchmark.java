package com.geekyhacker.uuidbenchmark;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.function.IntFunction;

public class KeyBenchmark implements AutoCloseable {

    static final int BATCH_SIZE = 50;

    public record Result(String name, int rows, long insertMillis, long indexBytes,
                         double leafDensity, double correlation) {

        @Override
        public String toString() {
            return String.format("%-12s rows=%d insert=%d ms index=%d kB leafDensity=%.1f%% correlation=%.3f",
                    name, rows, insertMillis, indexBytes / 1024, leafDensity, correlation);
        }
    }

    private final SessionFactory sessionFactory;

    public KeyBenchmark(String jdbcUrl, String user, String password) {
        Configuration configuration = new Configuration()
                .setProperty("jakarta.persistence.jdbc.url", jdbcUrl)
                .setProperty("jakarta.persistence.jdbc.user", user)
                .setProperty("jakarta.persistence.jdbc.password", password)
                .setProperty("hibernate.hbm2ddl.auto", "create")
                .setProperty("hibernate.jdbc.batch_size", String.valueOf(BATCH_SIZE))
                .setProperty("hibernate.order_inserts", "true")
                .addAnnotatedClass(SequenceItem.class)
                .addAnnotatedClass(RandomUuidItem.class)
                .addAnnotatedClass(UuidV7Item.class)
                .addAnnotatedClass(UlidItem.class);
        this.sessionFactory = configuration.buildSessionFactory();
        try (Session session = sessionFactory.openSession()) {
            session.doWork(connection -> {
                try (Statement st = connection.createStatement()) {
                    st.execute("create extension if not exists pgstattuple");
                }
            });
        }
    }

    public Result run(String name, String table, int rows, IntFunction<Object> factory) {
        long start = System.nanoTime();
        try (Session session = sessionFactory.openSession()) {
            Transaction tx = session.beginTransaction();
            for (int i = 0; i < rows; i++) {
                session.persist(factory.apply(i));
                if (i % BATCH_SIZE == BATCH_SIZE - 1) {
                    session.flush();
                    session.clear();
                }
            }
            tx.commit();
        }
        long millis = (System.nanoTime() - start) / 1_000_000;
        return collectStats(name, table, rows, millis);
    }

    private Result collectStats(String name, String table, int rows, long millis) {
        try (Session session = sessionFactory.openSession()) {
            return session.doReturningWork(connection -> {
                try (Statement st = connection.createStatement()) {
                    st.execute("analyze " + table);
                    ResultSet rs = st.executeQuery("""
                            select pg_relation_size('%1$s_pkey'),
                                   (select avg_leaf_density from pgstatindex('%1$s_pkey')),
                                   (select correlation from pg_stats
                                     where tablename = '%1$s' and attname = 'id')
                            """.formatted(table));
                    rs.next();
                    return new Result(name, rows, millis, rs.getLong(1), rs.getDouble(2), rs.getDouble(3));
                } catch (SQLException e) {
                    throw new IllegalStateException(e);
                }
            });
        }
    }

    @Override
    public void close() {
        sessionFactory.close();
    }
}
