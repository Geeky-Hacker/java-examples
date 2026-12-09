package com.geekyhacker.uuidbenchmark;

import com.geekyhacker.uuidbenchmark.KeyBenchmark.Result;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.junit.jupiter.api.Assertions.assertTrue;

@Testcontainers
class KeyBenchmarkTest {

    private static final int ROWS = 20_000;

    @Container
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:17");

    private static KeyBenchmark benchmark;

    @BeforeAll
    static void setUp() {
        benchmark = new KeyBenchmark(POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword());
    }

    @AfterAll
    static void tearDown() {
        benchmark.close();
    }

    @Test
    void timeOrderedKeysKeepIndexLocality() {
        Result sequence = benchmark.run("sequence", "seq_item", ROWS, i -> new SequenceItem("payload-" + i));
        Result random = benchmark.run("random uuid", "random_uuid_item", ROWS, i -> new RandomUuidItem("payload-" + i));
        Result v7 = benchmark.run("uuid v7", "uuid_v7_item", ROWS, i -> new UuidV7Item("payload-" + i));
        Result ulid = benchmark.run("ulid", "ulid_item", ROWS, i -> new UlidItem("payload-" + i));

        for (Result result : new Result[]{sequence, random, v7, ulid}) {
            System.out.println(result);
        }

        assertTrue(sequence.correlation() > 0.9, "sequence should follow insert order");
        assertTrue(v7.correlation() > 0.9, "uuid v7 should follow insert order");
        assertTrue(ulid.correlation() > 0.9, "ulid should follow insert order");
        assertTrue(Math.abs(random.correlation()) < 0.5, "random uuid should not follow insert order");
        assertTrue(v7.leafDensity() > random.leafDensity(),
                "uuid v7 index pages should be fuller than random uuid index pages");
    }
}
