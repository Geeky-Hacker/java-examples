package com.geekyhacker.hotswap;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class App {

    public static void main(String[] args) throws IOException {
        var greeter = new Greeter();
        var atStartup = Commands.scan(greeter);
        var input = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));

        System.out.println("ready, press Enter");
        while (input.readLine() != null) {
            System.out.println(greeter.greet()
                    + " | at startup " + atStartup
                    + " | now " + Commands.scan(greeter));
        }
    }
}
