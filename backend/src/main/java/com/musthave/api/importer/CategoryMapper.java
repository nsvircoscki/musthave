package com.musthave.api.importer;

import com.musthave.api.entity.Category;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public final class CategoryMapper {
    // A ordem importa: "Calça Moletom" é PANTS (não TOP) e "Denim Tears Boot" é SHOES (não PANTS)
    private static final List<Map.Entry<Category, Set<String>>> KEYWORDS = List.of(
            Map.entry(Category.SHOES, Set.of("shoe", "shoes", "sneaker", "sneakers", "boot", "boots", "slides",
                    "tênis", "tenis")),
            Map.entry(Category.PANTS, Set.of("pants", "pant", "jeans", "jean", "denim", "shorts", "trousers",
                    "sweatpants", "calça", "bermuda")),
            Map.entry(Category.TOP, Set.of("tee", "shirt", "hoodie", "hood", "crewneck", "sweatshirt", "sweater",
                    "jacket", "bomber", "zip", "rugby", "polo", "jersey", "camiseta", "moletom", "jaqueta",
                    "agasalho", "blusa", "regata", "camisa")),
            Map.entry(Category.HAT, Set.of("hat", "cap", "beanie", "bucket", "snapback", "skullcap",
                    "boné", "bone", "gorro"))
    );

    private CategoryMapper() {}

    public static Optional<Category> fromTitle(String title) {
        // palavras inteiras: "cap" não pode casar com "capsule"
        Set<String> words = Arrays.stream(title.toLowerCase().split("[^\\p{L}]+"))
                .collect(Collectors.toSet());

        return KEYWORDS.stream()
                .filter(entry -> entry.getValue().stream().anyMatch(words::contains))
                .map(Map.Entry::getKey)
                .findFirst();
    }
}
