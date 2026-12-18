package com.geekyhacker.springai.scope;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ScopeChecksTest {

    private final List<Document> unfiltered = List.of(
            new Document("1", Map.of("tenantId", "acme"), "acme invoice"),
            new Document("2", Map.of("tenantId", "globex"), "globex invoice"));

    @Test
    void guardRejectsResultsFromAnotherTenant() {
        assertThatThrownBy(() -> ScopeGuard.requireTenant(unfiltered, "acme"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("globex".isEmpty() ? "" : "Document 2");
    }

    @Test
    void guardAcceptsResultsInScope() {
        List<Document> own = List.of(unfiltered.get(0));

        assertThat(ScopeGuard.requireTenant(own, "acme")).containsExactlyElementsOf(own);
    }

    @Test
    void idsAbove2Pow53CollideWithDoubles() {
        long a = 9007199254740992L;
        long b = 9007199254740993L;

        assertThat(NumericFilter.naiveEquals(a, b)).isTrue();
        assertThat(NumericFilter.exactEquals(a, b)).isFalse();
    }

    @Test
    void exactComparisonStillMatchesEqualValues() {
        assertThat(NumericFilter.exactEquals(42L, 42)).isTrue();
    }
}
