package com.geekyhacker.jvmmemory;

import java.util.ArrayList;
import java.util.List;

/**
 * Leaks memory on purpose. Run it with a small heap to produce GC logs and a heap dump.
 */
public class LeakyApp {

    private static final List<byte[]> LEAK = new ArrayList<>();

    public static void main(String[] args) throws InterruptedException {
        while (true) {
            LEAK.add(new byte[1024 * 1024]);
            Thread.sleep(50);
        }
    }
}
