package com.geekyhacker.spring.binder;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.MutablePropertyValues;
import org.springframework.core.SpringVersion;
import org.springframework.validation.DataBinder;

class BinderAutoGrowTest {

    private static final int LIMIT = 256;
    private static final int INDEX = 5000;

    private static int bind(Form form, boolean directFieldAccess, String key) {
        DataBinder binder = new DataBinder(form);
        binder.setAutoGrowCollectionLimit(LIMIT);
        if (directFieldAccess) {
            binder.initDirectFieldAccess();
        }
        try {
            binder.bind(new MutablePropertyValues(Map.of(key, "x")));
        } catch (RuntimeException ex) {
            // the limit was enforced
        }
        return form.getItems().size();
    }

    @Test
    void beanPropertyAccessRespectsTheLimit() {
        int size = bind(new Form(), false, "items[" + INDEX + "]");

        assertTrue(size <= LIMIT, "list grew to " + size);
    }

    @Test
    void directFieldAccessIgnoresTheLimitOnAffectedVersion() {
        Assumptions.assumeTrue("7.0.10".equals(SpringVersion.getVersion()),
                "only meaningful on the affected 7.0.10");

        int size = bind(new Form(), true, "items[" + INDEX + "]");

        assertEquals(INDEX + 1, size);
    }

    @Test
    void guardRejectsLargeIndexes() {
        assertThrows(IllegalArgumentException.class,
                () -> IndexedParameterGuard.validate(Map.of("items[5000]", new String[] {"x"}), 255));
        assertThrows(IllegalArgumentException.class,
                () -> IndexedParameterGuard.validate(Map.of("items[99999999999]", new String[] {"x"}), 255));
    }

    @Test
    void guardAllowsSmallIndexes() {
        assertDoesNotThrow(
                () -> IndexedParameterGuard.validate(Map.of("items[3]", new String[] {"x"}, "name", new String[] {"y"}), 255));
    }
}
