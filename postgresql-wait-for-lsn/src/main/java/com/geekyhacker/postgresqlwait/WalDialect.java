package com.geekyhacker.postgresqlwait;

import java.time.Duration;

/**
 * The two statements that depend on the database: reading the current WAL position on the primary
 * and waiting for it on the standby. The wait statement must return a single status column.
 */
public interface WalDialect {

    String SUCCESS = "success";

    String currentLsnSql();

    String waitSql(String lsn, Duration timeout);
}
