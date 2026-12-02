package com.geekyhacker.ffmpeg;

import java.io.IOException;
import java.util.Arrays;

/** Test helper: prints READY, writes N bytes to stderr, then prints DONE. */
public final class NoisyChild {

    public static void main(String[] args) throws IOException {
        int total = Integer.parseInt(args[0]);
        System.out.println("READY");
        System.out.flush();

        byte[] chunk = new byte[1024];
        Arrays.fill(chunk, (byte) 'x');
        for (int written = 0; written < total; written += chunk.length) {
            System.err.write(chunk, 0, chunk.length);
        }
        System.err.flush();
        System.out.println("DONE");
        System.out.flush();
    }
}
