package com.geekyhacker.mcp;

import java.time.Instant;

public record AuditEntry(Instant at, String subject, String method,
                         String tool, String decision, String detail) {
}
