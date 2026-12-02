package com.geekyhacker.ffmpeg;

/** Test helper: behaves like a long running encode that keeps printing progress. */
public final class SleepyChild {

    public static void main(String[] args) throws InterruptedException {
        while (true) {
            System.out.println("progress=continue");
            System.out.flush();
            Thread.sleep(100);
        }
    }
}
