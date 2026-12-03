package com.musthave.api.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "clothes")
public class Clothing {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private Category category;

    private String name;
    private String brand;
    private BigDecimal price;
    private String currency;
    private String imageUrl;
    private String productUrl;
    private String externalId;
    private LocalDateTime updatedAt;

    protected Clothing() {}

    public Clothing(String brand, String externalId) {
        this.brand = brand;
        this.externalId = externalId;
    }

    public void update(Category category, String name, BigDecimal price, String currency,
                       String imageUrl, String productUrl) {
        this.category = category;
        this.name = name;
        this.price = price;
        this.currency = currency;
        this.imageUrl = imageUrl;
        this.productUrl = productUrl;
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Category getCategory() { return category; }
    public String getName() { return name; }
    public String getBrand() { return brand; }
    public BigDecimal getPrice() { return price; }
    public String getCurrency() { return currency; }
    public String getImageUrl() { return imageUrl; }
    public String getProductUrl() { return productUrl; }
}
