package com.musthave.api.dto;

import com.musthave.api.entity.Category;
import com.musthave.api.entity.Clothing;
import java.math.BigDecimal;

public record ClothingResponse(
        Long id,
        Category category,
        String name,
        String brand,
        BigDecimal price,
        String currency,
        String imageUrl,
        String productUrl
) {
    public static ClothingResponse from(Clothing c) {
        return new ClothingResponse(c.getId(), c.getCategory(), c.getName(),
                c.getBrand(), c.getPrice(), c.getCurrency(), c.getImageUrl(), c.getProductUrl());
    }
}
