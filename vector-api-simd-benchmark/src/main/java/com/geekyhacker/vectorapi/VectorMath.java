package com.geekyhacker.vectorapi;

import jdk.incubator.vector.FloatVector;
import jdk.incubator.vector.IntVector;
import jdk.incubator.vector.VectorOperators;
import jdk.incubator.vector.VectorSpecies;

/**
 * Scalar and Vector API versions of four common array loops.
 */
public final class VectorMath {

    private static final VectorSpecies<Float> F = FloatVector.SPECIES_PREFERRED;
    private static final VectorSpecies<Integer> I = IntVector.SPECIES_PREFERRED;

    private VectorMath() {
    }

    public static int floatLanes() {
        return F.length();
    }

    // out[i] = a[i] * x + b[i]

    public static void scaleAddScalar(float[] a, float[] b, float x, float[] out) {
        for (int i = 0; i < a.length; i++) {
            out[i] = a[i] * x + b[i];
        }
    }

    public static void scaleAddVector(float[] a, float[] b, float x, float[] out) {
        int i = 0;
        int bound = F.loopBound(a.length);
        for (; i < bound; i += F.length()) {
            FloatVector va = FloatVector.fromArray(F, a, i);
            FloatVector vb = FloatVector.fromArray(F, b, i);
            va.mul(x).add(vb).intoArray(out, i);
        }
        for (; i < a.length; i++) {
            out[i] = a[i] * x + b[i];
        }
    }

    // int sum

    public static int sumIntScalar(int[] a) {
        int sum = 0;
        for (int value : a) {
            sum += value;
        }
        return sum;
    }

    public static int sumIntVector(int[] a) {
        IntVector acc = IntVector.zero(I);
        int i = 0;
        int bound = I.loopBound(a.length);
        for (; i < bound; i += I.length()) {
            acc = acc.add(IntVector.fromArray(I, a, i));
        }
        int sum = acc.reduceLanes(VectorOperators.ADD);
        for (; i < a.length; i++) {
            sum += a[i];
        }
        return sum;
    }

    // float sum

    public static float sumFloatScalar(float[] a) {
        float sum = 0f;
        for (float value : a) {
            sum += value;
        }
        return sum;
    }

    public static float sumFloatVector(float[] a) {
        FloatVector acc = FloatVector.zero(F);
        int i = 0;
        int bound = F.loopBound(a.length);
        for (; i < bound; i += F.length()) {
            acc = acc.add(FloatVector.fromArray(F, a, i));
        }
        float sum = acc.reduceLanes(VectorOperators.ADD);
        for (; i < a.length; i++) {
            sum += a[i];
        }
        return sum;
    }

    // float dot product

    public static float dotFloatScalar(float[] a, float[] b) {
        float sum = 0f;
        for (int i = 0; i < a.length; i++) {
            sum += a[i] * b[i];
        }
        return sum;
    }

    public static float dotFloatVector(float[] a, float[] b) {
        FloatVector acc = FloatVector.zero(F);
        int i = 0;
        int bound = F.loopBound(a.length);
        for (; i < bound; i += F.length()) {
            FloatVector va = FloatVector.fromArray(F, a, i);
            FloatVector vb = FloatVector.fromArray(F, b, i);
            acc = va.fma(vb, acc);
        }
        float sum = acc.reduceLanes(VectorOperators.ADD);
        for (; i < a.length; i++) {
            sum += a[i] * b[i];
        }
        return sum;
    }
}
