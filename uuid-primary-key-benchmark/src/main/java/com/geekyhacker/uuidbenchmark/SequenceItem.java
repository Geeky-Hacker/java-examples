package com.geekyhacker.uuidbenchmark;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

@Entity
@Table(name = "seq_item")
public class SequenceItem {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_item_gen")
    @SequenceGenerator(name = "seq_item_gen", sequenceName = "seq_item_seq", allocationSize = 50)
    private Long id;

    private String payload;

    protected SequenceItem() {
    }

    public SequenceItem(String payload) {
        this.payload = payload;
    }

    public Long getId() {
        return id;
    }

    public String getPayload() {
        return payload;
    }
}
