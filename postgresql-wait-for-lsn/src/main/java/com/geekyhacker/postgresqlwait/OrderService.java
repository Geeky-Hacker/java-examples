package com.geekyhacker.postgresqlwait;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;

public class OrderService {

    private static final String SELECT_ITEMS = "SELECT item FROM orders ORDER BY id";

    private final JdbcTemplate jdbc;
    private final WalDialect dialect;
    private final Duration timeout;

    public OrderService(JdbcTemplate jdbc, WalDialect dialect, Duration timeout) {
        this.jdbc = jdbc;
        this.dialect = dialect;
        this.timeout = timeout;
    }

    /**
     * Writes on the primary and returns the WAL position right after the write.
     */
    public String save(String item) {
        return RouteContext.call(Route.PRIMARY, () -> {
            jdbc.update("INSERT INTO orders(item) VALUES (?)", item);
            return jdbc.queryForObject(dialect.currentLsnSql(), String.class);
        });
    }

    /**
     * The naive read: straight to the replica, no consistency guarantee.
     */
    public List<String> findAllFromReplica() {
        return RouteContext.call(Route.REPLICA, () -> jdbc.queryForList(SELECT_ITEMS, String.class));
    }

    /**
     * Reads from the replica once it has reached minLsn. Falls back to the primary if it does not
     * catch up within the timeout.
     */
    public List<String> findAll(String minLsn) {
        return readAfterWait(minLsn).orElseGet(() ->
                RouteContext.call(Route.PRIMARY, () -> jdbc.queryForList(SELECT_ITEMS, String.class)));
    }

    private Optional<List<String>> readAfterWait(String lsn) {
        return RouteContext.call(Route.REPLICA, () -> jdbc.execute((ConnectionCallback<Optional<List<String>>>) con -> {
            try (Statement st = con.createStatement()) {
                String status;
                try (ResultSet rs = st.executeQuery(dialect.waitSql(lsn, timeout))) {
                    rs.next();
                    status = rs.getString(1);
                }
                if (!WalDialect.SUCCESS.equals(status)) {
                    return Optional.empty();
                }
                return Optional.of(queryItems(st));
            }
        }));
    }

    private static List<String> queryItems(Statement st) throws SQLException {
        List<String> items = new ArrayList<>();
        try (ResultSet rs = st.executeQuery(SELECT_ITEMS)) {
            while (rs.next()) {
                items.add(rs.getString(1));
            }
        }
        return items;
    }
}
