package com.geekyhacker.ffm;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.nio.charset.StandardCharsets;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;
import static java.lang.foreign.ValueLayout.JAVA_LONG;

/**
 * Calls libc functions through the Foreign Function and Memory API.
 */
public final class NativeCalls {

    private static final Linker LINKER = Linker.nativeLinker();

    private static final MethodHandle STRLEN = LINKER.downcallHandle(
            LINKER.defaultLookup().find("strlen").orElseThrow(),
            FunctionDescriptor.of(JAVA_LONG, ADDRESS));

    private static final MethodHandle QSORT = LINKER.downcallHandle(
            LINKER.defaultLookup().find("qsort").orElseThrow(),
            FunctionDescriptor.ofVoid(ADDRESS, JAVA_LONG, JAVA_LONG, ADDRESS));

    private static final FunctionDescriptor COMPARE_DESC =
            FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS);

    private static final MethodHandle COMPARE = findCompare();

    private NativeCalls() {
    }

    private static MethodHandle findCompare() {
        try {
            return MethodHandles.lookup().findStatic(
                    NativeCalls.class, "compare", COMPARE_DESC.toMethodType());
        } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    /** Called by native qsort through an upcall stub. */
    private static int compare(MemorySegment a, MemorySegment b) {
        return Integer.compare(
                a.reinterpret(Integer.BYTES).get(JAVA_INT, 0),
                b.reinterpret(Integer.BYTES).get(JAVA_INT, 0));
    }

    /** Returns the number of bytes (not characters) of the UTF-8 encoded text. */
    public static long strlen(String text) {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        try (Arena arena = Arena.ofConfined()) {
            // allocate() zero-fills the memory, so the C string is null-terminated
            MemorySegment cString = arena.allocate(bytes.length + 1L);
            cString.copyFrom(MemorySegment.ofArray(bytes));
            return (long) STRLEN.invokeExact(cString);
        } catch (Throwable t) {
            throw new IllegalStateException("strlen call failed", t);
        }
    }

    /** Sorts a copy of the values with native qsort and a Java comparator. */
    public static int[] sort(int[] values) {
        if (values.length == 0) {
            return new int[0];
        }
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment array = arena.allocate(
                    JAVA_INT.byteSize() * values.length, JAVA_INT.byteAlignment());
            for (int i = 0; i < values.length; i++) {
                array.setAtIndex(JAVA_INT, i, values[i]);
            }
            MemorySegment comparator = LINKER.upcallStub(COMPARE, COMPARE_DESC, arena);
            QSORT.invokeExact(array, (long) values.length, JAVA_INT.byteSize(), comparator);
            return array.toArray(JAVA_INT);
        } catch (Throwable t) {
            throw new IllegalStateException("qsort call failed", t);
        }
    }
}
