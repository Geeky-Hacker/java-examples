package com.geekyhacker.mongodbhibernate;

import com.mongodb.hibernate.annotations.ObjectIdGenerator;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.bson.types.ObjectId;

@Entity
@Table(name = "items")
public class OrderItem {

    @Id
    @ObjectIdGenerator
    private ObjectId id;

    private String product;

    @ManyToOne
    @JoinColumn(name = "orderId")
    private Order order;

    public OrderItem() {
    }

    public OrderItem(String product) {
        this.product = product;
    }

    public ObjectId getId() {
        return id;
    }

    public String getProduct() {
        return product;
    }

    public Order getOrder() {
        return order;
    }

    void setOrder(Order order) {
        this.order = order;
    }
}
