package com.geekyhacker.compaction;

public record Message(Role role, String text, String toolName) {

    public enum Role { USER, ASSISTANT, TOOL }

    public static Message user(String text) {
        return new Message(Role.USER, text, null);
    }

    public static Message assistant(String text) {
        return new Message(Role.ASSISTANT, text, null);
    }

    public static Message tool(String toolName, String text) {
        return new Message(Role.TOOL, text, toolName);
    }
}
