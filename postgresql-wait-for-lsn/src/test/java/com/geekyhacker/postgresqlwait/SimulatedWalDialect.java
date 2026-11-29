package com.geekyhacker.postgresqlwait;

import java.time.Duration;

/**
 * Maps the two statements to H2 aliases backed by SimulatedWal.
 */
class SimulatedWalDialect implements WalDialect {

    @Override
    public String currentLsnSql() {
        return "SELECT SIM_CURRENT_LSN()";
    }

    @Override
    public String waitSql(String lsn, Duration timeout) {
        PostgresWalDialect.requireLsn(lsn);
        return "SELECT SIM_WAIT('" + lsn + "', " + timeout.toMillis() + ")";
    }
}
