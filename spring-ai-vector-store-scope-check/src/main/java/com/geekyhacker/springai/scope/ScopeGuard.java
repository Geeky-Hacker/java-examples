package com.geekyhacker.springai.scope;

import java.util.List;

public final class ScopeGuard {

    private ScopeGuard() {
    }

    public static List<Document> requireTenant(List<Document> results, String tenantId) {
        for (Document document : results) {
            Object owner = document.metadata().get("tenantId");
            if (!tenantId.equals(owner)) {
                throw new IllegalStateException(
                        "Document " + document.id() + " is outside the scope of tenant " + tenantId);
            }
        }
        return results;
    }
}
