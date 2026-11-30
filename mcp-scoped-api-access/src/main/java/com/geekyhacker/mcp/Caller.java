package com.geekyhacker.mcp;

import java.util.Set;

public record Caller(String subject, Set<String> scopes) {

    public boolean hasScope(String scope) {
        return scopes.contains(scope);
    }
}
