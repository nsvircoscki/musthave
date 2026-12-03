package com.musthave.api.entity;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "saved_items")
public class SavedItem {
    @EmbeddedId
    private Key id;

    // clothing_id é parte da chave composta e FK ao mesmo tempo
    @MapsId("clothingId")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "clothing_id")
    private Clothing clothing;

    private LocalDateTime savedAt;

    protected SavedItem() {}

    public SavedItem(Long userId, Clothing clothing) {
        this.id = new Key(userId, clothing.getId());
        this.clothing = clothing;
        this.savedAt = LocalDateTime.now();
    }

    public Clothing getClothing() { return clothing; }
    public LocalDateTime getSavedAt() { return savedAt; }

    @Embeddable
    public static class Key implements Serializable {
        private Long userId;
        private Long clothingId;

        protected Key() {}

        public Key(Long userId, Long clothingId) {
            this.userId = userId;
            this.clothingId = clothingId;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof Key k && Objects.equals(userId, k.userId) && Objects.equals(clothingId, k.clothingId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(userId, clothingId);
        }
    }
}
