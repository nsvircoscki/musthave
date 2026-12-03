package com.musthave.api.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
public class OrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY)
    private Clothing clothing;

    private String name;
    private BigDecimal price;
    private String currency;
    private String imageUrl;
    private int quantity;

    protected OrderItem() {}

    OrderItem(Order order, Clothing clothing, int quantity) {
        this.order = order;
        this.clothing = clothing;
        this.name = clothing.getName();
        this.price = clothing.getPrice();
        this.currency = clothing.getCurrency();
        this.imageUrl = clothing.getImageUrl();
        this.quantity = quantity;
    }

    public Clothing getClothing() { return clothing; }
    public String getName() { return name; }
    public BigDecimal getPrice() { return price; }
    public String getCurrency() { return currency; }
    public String getImageUrl() { return imageUrl; }
    public int getQuantity() { return quantity; }
}
