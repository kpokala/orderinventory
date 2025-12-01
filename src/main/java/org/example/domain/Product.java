package org.example.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "products", uniqueConstraints = @UniqueConstraint(columnNames = "sku"))
public class Product {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private String sku;
    private String name;
    private Double price;
    private Integer availableQuantity;

    public Product() {}
    public Product(String sku, String name, Double price, Integer availableQuantity) {
        this.sku = sku; this.name = name; this.price = price; this.availableQuantity = availableQuantity;
    }

    // getters & setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id;  }
    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }
    public Integer getAvailableQuantity() { return availableQuantity; }
    public void setAvailableQuantity(Integer availableQuantity) { this.availableQuantity = availableQuantity; }
}
