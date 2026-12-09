package com.geekyhacker.uuidbenchmark;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.UuidGenerator;

import java.util.UUID;

@Entity
@Table(name = "random_uuid_item")
public class RandomUuidItem {

    @Id
    @UuidGenerator(style = UuidGenerator.Style.RANDOM)
    private UUID id;

    private String payload;

    protected RandomUuidItem() {
    }

    public RandomUuidItem(String payload) {
        this.payload = payload;
    }

    public UUID getId() {
        return id;
    }

    public String getPayload() {
        return payload;
    }
}
