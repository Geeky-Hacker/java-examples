package com.geekyhacker.vectorapi;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class VectorMathTest {

    private float[] randomFloats(int size, long seed) {
        Random random = new Random(seed);
        float[] values = new float[size];
        for (int i = 0; i < size; i++) {
            values[i] = random.nextFloat();
        }
        return values;
    }

    private void assertClose(float expected, float actual) {
        // lanes add in a different order, so exact equality is not expected
        float tolerance = 1e-3f * Math.max(1f, Math.abs(expected));
        assertEquals(expected, actual, tolerance);
    }

    @Test
    void preferredSpeciesHasAtLeastOneLane() {
        assertTrue(VectorMath.floatLanes() >= 1);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 7, 16, 17, 100, 1023, 4096})
    void scaleAddMatchesScalarExactly(int size) {
        float[] a = randomFloats(size, 1);
        float[] b = randomFloats(size, 2);
        float[] expected = new float[size];
        float[] actual = new float[size];

        VectorMath.scaleAddScalar(a, b, 1.5f, expected);
        VectorMath.scaleAddVector(a, b, 1.5f, actual);

        assertArrayEquals(expected, actual);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 7, 16, 17, 100, 1023, 4096})
    void intSumMatchesScalarExactly(int size) {
        Random random = new Random(3);
        int[] values = new int[size];
        for (int i = 0; i < size; i++) {
            values[i] = random.nextInt(100);
        }

        assertEquals(VectorMath.sumIntScalar(values), VectorMath.sumIntVector(values));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 7, 16, 17, 100, 1023, 4096})
    void floatSumIsCloseToScalar(int size) {
        float[] a = randomFloats(size, 4);

        assertClose(VectorMath.sumFloatScalar(a), VectorMath.sumFloatVector(a));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 7, 16, 17, 100, 1023, 4096})
    void dotProductIsCloseToScalar(int size) {
        float[] a = randomFloats(size, 5);
        float[] b = randomFloats(size, 6);

        assertClose(VectorMath.dotFloatScalar(a, b), VectorMath.dotFloatVector(a, b));
    }
}
