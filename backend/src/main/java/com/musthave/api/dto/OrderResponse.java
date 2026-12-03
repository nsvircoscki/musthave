package com.musthave.api.dto;

import com.musthave.api.entity.Order;
import com.musthave.api.entity.OrderItem;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(Long id, LocalDateTime createdAt, List<Item> items) {
    public record Item(Long clothingId, String name, BigDecimal price, String currency, String imageUrl, int quantity) {
        static Item from(OrderItem i) {
            Long clothingId = i.getClothing() != null ? i.getClothing().getId() : null;
            return new Item(clothingId, i.getName(), i.getPrice(), i.getCurrency(), i.getImageUrl(), i.getQuantity());
        }
    }

    public static OrderResponse from(Order o) {
        return new OrderResponse(o.getId(), o.getCreatedAt(), o.getItems().stream().map(Item::from).toList());
    }
}
