package com.geekyhacker.springai.scope;

import java.math.BigDecimal;

public final class NumericFilter {

    private NumericFilter() {
    }

    /** Compares through double, like the vulnerable evaluator. Loses precision above 2^53. */
    public static boolean naiveEquals(Number a, Number b) {
        return a.doubleValue() == b.doubleValue();
    }

    /** Compares exactly through BigDecimal. */
    public static boolean exactEquals(Number a, Number b) {
        try {
            return new BigDecimal(a.toString()).compareTo(new BigDecimal(b.toString())) == 0;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Cannot compare exactly: " + a + " and " + b, e);
        }
    }
}
