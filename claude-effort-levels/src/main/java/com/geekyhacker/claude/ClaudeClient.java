package com.geekyhacker.claude;

public interface ClaudeClient {

    RunResult run(String model, String effort, String task);
}
