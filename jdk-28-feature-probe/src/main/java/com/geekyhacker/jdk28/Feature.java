package com.geekyhacker.jdk28;

/**
 * A JDK 28 feature and one class (and optionally one method name) that proves it is present.
 */
public record Feature(int jep, String name, String status, String className, String methodName) {
}
