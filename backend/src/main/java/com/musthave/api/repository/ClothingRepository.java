package com.musthave.api.repository;

import com.musthave.api.entity.Category;
import com.musthave.api.entity.Clothing;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ClothingRepository extends JpaRepository<Clothing, Long> {
    List<Clothing> findByCategoryOrderById(Category category);

    Optional<Clothing> findByBrandAndExternalId(String brand, String externalId);
}
