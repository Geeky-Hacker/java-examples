package com.geekyhacker.compaction;

public record Message(Role role, String text) {

    public enum Role { USER, ASSISTANT, TOOL_RESULT }

    /** Rough estimate, about four characters per token. */
    public int tokens() {
        return (int) Math.ceil(text.length() / 4.0);
    }
}
