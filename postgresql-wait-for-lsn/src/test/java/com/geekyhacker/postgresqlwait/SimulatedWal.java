package com.geekyhacker.postgresqlwait;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Test-only simulation of WAL positions. The LSN is the number of rows on the primary; the replica
 * "replays" up to the position the test replicator last applied. Methods are called from H2 aliases.
 */
public final class SimulatedWal {

    private static final AtomicLong REPLAYED = new AtomicLong();

    private SimulatedWal() {
    }

    public static void reset() {
        REPLAYED.set(0);
    }

    public static void replayedUpTo(long position) {
        REPLAYED.set(position);
    }

    public static String currentLsn(Connection con) throws SQLException {
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM orders")) {
            rs.next();
            return "0/" + Long.toHexString(rs.getLong(1));
        }
    }

    public static String waitForLsn(String lsn, long timeoutMillis) throws InterruptedException {
        long target = Long.parseLong(lsn.substring(lsn.indexOf('/') + 1), 16);
        long deadline = System.nanoTime() + timeoutMillis * 1_000_000L;
        while (REPLAYED.get() < target) {
            if (System.nanoTime() >= deadline) {
                return "timeout";
            }
            Thread.sleep(10);
        }
        return "success";
    }
}
