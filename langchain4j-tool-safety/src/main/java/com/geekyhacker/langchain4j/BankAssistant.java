package com.geekyhacker.langchain4j;

import dev.langchain4j.service.Result;

/** A plain assistant. It has no resume method because nothing in it can suspend. */
public interface BankAssistant {

    Result<String> chat(String message);
}
