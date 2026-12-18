package com.geekyhacker.micronaut;

import io.micronaut.context.ApplicationContext;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BookServiceTest {

    private static final Map<String, Object> PROPERTIES = Map.of(
            "micronaut.retry.policies.books.attempts", "3",
            "micronaut.retry.policies.books.delay", "10ms");

    @Test
    void namedPolicyRetriesUntilSuccess() {
        try (ApplicationContext ctx = ApplicationContext.run(PROPERTIES)) {
            BookService service = ctx.getBean(BookService.class);

            assertEquals("Effective Java", service.fetchTitle());
            assertEquals(3, service.calls());
        }
    }

    @Test
    void annotationOverridesAttemptsOfThePolicy() {
        try (ApplicationContext ctx = ApplicationContext.run(PROPERTIES)) {
            BookService service = ctx.getBean(BookService.class);

            assertThrows(IllegalStateException.class, service::fetchTitleOnce);
            // first call plus one retry
            assertEquals(2, service.onceCalls());
        }
    }

    @Test
    void unknownPolicyNameFailsTheCall() {
        try (ApplicationContext ctx = ApplicationContext.run(PROPERTIES)) {
            BookService service = ctx.getBean(BookService.class);

            assertThrows(IllegalStateException.class, service::fetchWithUnknownPolicy);
            assertEquals(0, service.unknownCalls());
        }
    }
}
