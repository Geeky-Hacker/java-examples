package com.geekyhacker.uuidbenchmark;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.UuidGenerator;

import java.util.UUID;

@Entity
@Table(name = "uuid_v7_item")
public class UuidV7Item {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    private UUID id;

    private String payload;

    protected UuidV7Item() {
    }

    public UuidV7Item(String payload) {
        this.payload = payload;
    }

    public UUID getId() {
        return id;
    }

    public String getPayload() {
        return payload;
    }
}
