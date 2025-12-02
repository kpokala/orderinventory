package org.techtest.domain;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String customerEmail;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<OrderItem> items = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    private Status status = Status.NEW;

    public enum Status { NEW, RESERVED, FULFILLED }

    public Order() {}
    public Order(String customerEmail) { this.customerEmail = customerEmail; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCustomerEmail() { return customerEmail; }
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }

    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) {
        this.items.clear();
        for (OrderItem it : items) addItem(it);
    }

    public void addItem(OrderItem it) {
        it.setOrder(this);
        this.items.add(it);
    }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
}