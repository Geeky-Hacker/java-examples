package com.geekyhacker.hotswap;

public class Greeter {
    private int calls;

    public String greet() {
        calls++;
        return "Hi there, call " + calls;
    }
}
