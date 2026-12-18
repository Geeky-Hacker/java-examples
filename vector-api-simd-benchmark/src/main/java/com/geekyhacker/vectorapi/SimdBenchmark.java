package com.geekyhacker.vectorapi;

import java.util.Random;
import java.util.concurrent.TimeUnit;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;

@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 5, time = 1)
@Fork(value = 1, jvmArgsAppend = {"--add-modules=jdk.incubator.vector"})
public class SimdBenchmark {

    @Param({"4096", "4194304"})
    int size;

    float[] a;
    float[] b;
    float[] out;
    int[] ints;

    @Setup
    public void setup() {
        Random random = new Random(42);
        a = new float[size];
        b = new float[size];
        out = new float[size];
        ints = new int[size];
        for (int i = 0; i < size; i++) {
            a[i] = random.nextFloat();
            b[i] = random.nextFloat();
            ints[i] = random.nextInt(100);
        }
    }

    @Benchmark
    public float[] scaleAddScalar() {
        VectorMath.scaleAddScalar(a, b, 1.5f, out);
        return out;
    }

    @Benchmark
    public float[] scaleAddVector() {
        VectorMath.scaleAddVector(a, b, 1.5f, out);
        return out;
    }

    @Benchmark
    public int sumIntScalar() {
        return VectorMath.sumIntScalar(ints);
    }

    @Benchmark
    public int sumIntVector() {
        return VectorMath.sumIntVector(ints);
    }

    @Benchmark
    public float sumFloatScalar() {
        return VectorMath.sumFloatScalar(a);
    }

    @Benchmark
    public float sumFloatVector() {
        return VectorMath.sumFloatVector(a);
    }

    @Benchmark
    public float dotScalar() {
        return VectorMath.dotFloatScalar(a, b);
    }

    @Benchmark
    public float dotVector() {
        return VectorMath.dotFloatVector(a, b);
    }
}
