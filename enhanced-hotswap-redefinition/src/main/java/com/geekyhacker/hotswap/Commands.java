package com.geekyhacker.hotswap;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.List;

public final class Commands {

    private Commands() {
    }

    /** Public, parameterless methods returning a String. */
    public static List<String> scan(Object target) {
        return Arrays.stream(target.getClass().getDeclaredMethods())
                .filter(method -> Modifier.isPublic(method.getModifiers()))
                .filter(method -> method.getParameterCount() == 0)
                .filter(method -> method.getReturnType() == String.class)
                .map(Method::getName)
                .sorted()
                .toList();
    }
}
