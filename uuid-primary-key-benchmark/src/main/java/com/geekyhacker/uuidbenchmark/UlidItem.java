package com.geekyhacker.uuidbenchmark;

import com.github.f4b6a3.ulid.UlidCreator;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "ulid_item")
public class UlidItem {

    // the C collation makes PostgreSQL compare bytewise, so text order equals ULID order
    @Id
    @Column(columnDefinition = "char(26) collate \"C\"")
    private String id = UlidCreator.getMonotonicUlid().toString();

    private String payload;

    protected UlidItem() {
    }

    public UlidItem(String payload) {
        this.payload = payload;
    }

    public String getId() {
        return id;
    }

    public String getPayload() {
        return payload;
    }
}
