package com.musthave.api.repository;

import com.musthave.api.entity.SavedItem;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SavedItemRepository extends JpaRepository<SavedItem, SavedItem.Key> {
    // traz as roupas na mesma consulta (evita N+1)
    @EntityGraph(attributePaths = "clothing")
    List<SavedItem> findByIdUserIdOrderBySavedAtDesc(Long userId);
}
