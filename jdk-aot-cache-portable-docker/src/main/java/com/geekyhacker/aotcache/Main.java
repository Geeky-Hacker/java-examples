package com.geekyhacker.aotcache;

public class Main {

    public static void main(String[] args) {
        System.out.print(DockerfileGenerator.generate(
                "eclipse-temurin:25-jre-alpine", "master.jar", Runtime.version()));
    }
}
