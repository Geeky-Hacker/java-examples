package com.geekyhacker.hotswap;

public class Greeter {
    private static String punctuation = "!";
    private int calls;
    private String name = "reader";

    public String greet() {
        calls++;
        return "Hi " + name + ", call " + calls + punctuation;
    }

    public String status() {
        return "calls so far: " + calls;
    }
}
