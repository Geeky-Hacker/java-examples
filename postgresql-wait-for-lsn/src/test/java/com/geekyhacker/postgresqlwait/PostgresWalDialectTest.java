package com.geekyhacker.postgresqlwait;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Duration;

import org.junit.jupiter.api.Test;

class PostgresWalDialectTest {

    private final PostgresWalDialect dialect = new PostgresWalDialect();

    @Test
    void buildsWaitStatementWithTimeoutAndNoThrow() {
        assertEquals("WAIT FOR LSN '0/0306EE20' WITH (TIMEOUT '100ms', NO_THROW)",
                dialect.waitSql("0/0306EE20", Duration.ofMillis(100)));
    }

    @Test
    void readsCurrentLsnFromPrimary() {
        assertEquals("SELECT pg_current_wal_insert_lsn()", dialect.currentLsnSql());
    }

    @Test
    void rejectsAnythingThatIsNotAnLsn() {
        assertThrows(IllegalArgumentException.class,
                () -> dialect.waitSql("0/1'; DROP TABLE orders; --", Duration.ofMillis(100)));
    }

    @Test
    void rejectsZeroTimeoutBecauseItWaitsForever() {
        assertThrows(IllegalArgumentException.class,
                () -> dialect.waitSql("0/0306EE20", Duration.ZERO));
    }
}
