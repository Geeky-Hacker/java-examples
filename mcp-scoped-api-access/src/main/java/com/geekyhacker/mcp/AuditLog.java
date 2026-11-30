package com.geekyhacker.mcp;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class AuditLog {

    private static final System.Logger LOGGER = System.getLogger("mcp.audit");

    private final List<AuditEntry> entries = new CopyOnWriteArrayList<>();

    public void record(String subject, String method, String tool, String decision, String detail) {
        AuditEntry entry = new AuditEntry(Instant.now(), subject, method, tool, decision, detail);
        entries.add(entry);
        LOGGER.log(System.Logger.Level.INFO,
                "subject={0} method={1} tool={2} decision={3} detail={4}",
                subject, method, tool, decision, detail);
    }

    public List<AuditEntry> entries() {
        return List.copyOf(entries);
    }
}
