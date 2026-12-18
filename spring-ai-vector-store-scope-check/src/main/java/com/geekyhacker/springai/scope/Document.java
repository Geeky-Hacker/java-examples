package com.geekyhacker.springai.scope;

import java.util.Map;

public record Document(String id, Map<String, Object> metadata, String text) {
}
