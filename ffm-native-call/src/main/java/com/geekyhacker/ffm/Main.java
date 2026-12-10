package com.geekyhacker.ffm;

import java.util.Arrays;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        System.out.println("strlen(\"Hello\") = " + NativeCalls.strlen("Hello"));
        System.out.println("sorted = " + Arrays.toString(NativeCalls.sort(new int[] {5, 3, 9, 1, 7})));
    }
}
