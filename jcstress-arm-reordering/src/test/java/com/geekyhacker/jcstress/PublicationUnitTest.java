package com.geekyhacker.jcstress;

import com.geekyhacker.jcstress.PublicationTest.AcquireReleasePublication;
import com.geekyhacker.jcstress.PublicationTest.FinalFieldPublication;
import com.geekyhacker.jcstress.PublicationTest.OpaquePublication;
import com.geekyhacker.jcstress.PublicationTest.PlainPublication;
import com.geekyhacker.jcstress.PublicationTest.VolatilePublication;
import org.junit.jupiter.api.Test;
import org.openjdk.jcstress.infra.results.IIII_Result;
import org.openjdk.jcstress.infra.runners.TestList;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PublicationUnitTest {

    private static final List<Integer> NOT_PUBLISHED = List.of(-1, -1, -1, -1);
    private static final List<Integer> COMPLETE = List.of(1, 2, 3, 4);

    @Test
    void jcstressHarnessContainsAllVariants() {
        List<String> variants = List.of("PlainPublication", "OpaquePublication", "VolatilePublication",
                "AcquireReleasePublication", "FinalFieldPublication");

        for (String variant : variants) {
            assertTrue(TestList.tests().stream().anyMatch(name -> name.endsWith(variant)),
                    () -> "Missing jcstress test: " + variant);
        }
    }

    @Test
    void readerSeesNothingBeforeAndEverythingAfterTheWrite() {
        check(new PlainPublication(), PlainPublication::writer, PlainPublication::reader);
        check(new OpaquePublication(), OpaquePublication::writer, OpaquePublication::reader);
        check(new VolatilePublication(), VolatilePublication::writer, VolatilePublication::reader);
        check(new AcquireReleasePublication(), AcquireReleasePublication::writer, AcquireReleasePublication::reader);
        check(new FinalFieldPublication(), FinalFieldPublication::writer, FinalFieldPublication::reader);
    }

    // A smoke test only, the real stress testing is done by jcstress
    @Test
    void safeVariantsNeverExposePartialObjects() {
        try (ExecutorService pool = Executors.newFixedThreadPool(2)) {
            race(pool, VolatilePublication::new, VolatilePublication::writer, VolatilePublication::reader);
            race(pool, AcquireReleasePublication::new, AcquireReleasePublication::writer,
                    AcquireReleasePublication::reader);
            race(pool, FinalFieldPublication::new, FinalFieldPublication::writer, FinalFieldPublication::reader);
        }
    }

    private static <S> void check(S state, Consumer<S> writer, BiConsumer<S, IIII_Result> reader) {
        IIII_Result before = new IIII_Result();
        reader.accept(state, before);
        assertEquals(NOT_PUBLISHED, values(before));

        writer.accept(state);

        IIII_Result after = new IIII_Result();
        reader.accept(state, after);
        assertEquals(COMPLETE, values(after));
    }

    private static <S> void race(ExecutorService pool, Supplier<S> factory, Consumer<S> writer,
                                 BiConsumer<S, IIII_Result> reader) {
        for (int i = 0; i < 2_000; i++) {
            S state = factory.get();
            IIII_Result result = new IIII_Result();
            CompletableFuture.allOf(
                    CompletableFuture.runAsync(() -> writer.accept(state), pool),
                    CompletableFuture.runAsync(() -> reader.accept(state, result), pool)
            ).join();

            List<Integer> seen = values(result);
            assertTrue(seen.equals(NOT_PUBLISHED) || seen.equals(COMPLETE), () -> "Partial object: " + seen);
        }
    }

    private static List<Integer> values(IIII_Result r) {
        return List.of(r.r1, r.r2, r.r3, r.r4);
    }
}
