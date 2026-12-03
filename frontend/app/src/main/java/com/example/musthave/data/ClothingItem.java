package com.example.musthave.data;

import com.example.musthave.data.api.ApiModels;

import java.math.BigDecimal;

public class ClothingItem {

    public static final String CATEGORY_HAT = "HAT";
    public static final String CATEGORY_TOP = "TOP";
    public static final String CATEGORY_PANTS = "PANTS";
    public static final String CATEGORY_SHOES = "SHOES";

    public final String id;
    public final String category;
    public final String name;
    public final String brand;
    public final String price;
    public final BigDecimal amount;
    public final String currency;
    public final String imageUrl;
    public final String productUrl;

    public ClothingItem(String id, String category, String name, String brand, String price,
                        BigDecimal amount, String currency, String imageUrl, String productUrl) {
        this.id = id;
        this.category = category;
        this.name = name;
        this.brand = brand;
        this.price = price;
        this.amount = amount != null ? amount : BigDecimal.ZERO;
        this.currency = currency != null ? currency : "BRL";
        this.imageUrl = imageUrl;
        this.productUrl = productUrl;
    }

    public ClothingItem(String id, String category, String name, String brand, String price,
                        String imageUrl, String productUrl) {
        this(id, category, name, brand, price, parseAmount(price),
                price != null && price.startsWith("US$") ? "USD" : "BRL", imageUrl, productUrl);
    }

    public static ClothingItem fromApi(ApiModels.ClothingResponse c) {
        return new ClothingItem(String.valueOf(c.id), c.category, c.name, c.brand,
                ClothingRepository.formatPrice(c.price, c.currency), c.price, c.currency, c.imageUrl, c.productUrl);
    }

    public Long apiId() {
        try {
            return Long.parseLong(id);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static BigDecimal parseAmount(String price) {
        if (price == null) {
            return BigDecimal.ZERO;
        }
        String digits = price.replaceAll("[^0-9,]", "").replace(',', '.');
        try {
            return digits.isEmpty() ? BigDecimal.ZERO : new BigDecimal(digits);
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }
}
