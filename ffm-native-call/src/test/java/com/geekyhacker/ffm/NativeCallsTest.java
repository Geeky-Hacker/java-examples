package com.geekyhacker.ffm;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;

import org.junit.jupiter.api.Test;

import static java.lang.foreign.ValueLayout.JAVA_BYTE;
import static java.lang.foreign.ValueLayout.JAVA_INT;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NativeCallsTest {

    @Test
    void strlenCountsBytes() {
        assertEquals(5, NativeCalls.strlen("Hello"));
        assertEquals(0, NativeCalls.strlen(""));
    }

    @Test
    void strlenCountsUtf8BytesNotCharacters() {
        assertEquals(6, NativeCalls.strlen("héllo"));
    }

    @Test
    void qsortSortsWithJavaComparator() {
        int[] input = {0, 9, 3, 4, 6, 5, 1, 8, 2, 7};

        assertArrayEquals(new int[] {0, 1, 2, 3, 4, 5, 6, 7, 8, 9}, NativeCalls.sort(input));
        // the input array is not modified
        assertEquals(0, input[0]);
        assertEquals(9, input[1]);
    }

    @Test
    void readingPastTheEndOfASegmentThrows() {
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment segment = arena.allocate(64);
            assertThrows(IndexOutOfBoundsException.class, () -> segment.get(JAVA_BYTE, 64));
        }
    }

    @Test
    void usingASegmentAfterItsArenaIsClosedThrows() {
        Arena arena = Arena.ofConfined();
        MemorySegment segment = arena.allocate(8);
        arena.close();

        assertThrows(IllegalStateException.class, () -> segment.get(JAVA_INT, 0));
    }
}
