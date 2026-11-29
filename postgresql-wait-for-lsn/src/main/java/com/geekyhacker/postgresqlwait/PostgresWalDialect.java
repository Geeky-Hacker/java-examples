package com.geekyhacker.postgresqlwait;

import java.time.Duration;
import java.util.regex.Pattern;

/**
 * PostgreSQL 19 implementation based on WAIT FOR LSN.
 */
public class PostgresWalDialect implements WalDialect {

    private static final Pattern LSN = Pattern.compile("[0-9A-Fa-f]{1,8}/[0-9A-Fa-f]{1,8}");

    @Override
    public String currentLsnSql() {
        return "SELECT pg_current_wal_insert_lsn()";
    }

    @Override
    public String waitSql(String lsn, Duration timeout) {
        requireLsn(lsn);
        if (timeout == null || timeout.toMillis() <= 0) {
            // a zero timeout means "wait forever" in PostgreSQL, which we never want here
            throw new IllegalArgumentException("Timeout must be at least one millisecond");
        }
        return "WAIT FOR LSN '" + lsn + "' WITH (TIMEOUT '" + timeout.toMillis() + "ms', NO_THROW)";
    }

    static void requireLsn(String lsn) {
        // WAIT is a utility command and cannot take bind parameters, so the value is validated instead
        if (lsn == null || !LSN.matcher(lsn).matches()) {
            throw new IllegalArgumentException("Not a valid LSN: " + lsn);
        }
    }
}
