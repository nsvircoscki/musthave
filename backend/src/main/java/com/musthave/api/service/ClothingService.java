package com.musthave.api.service;

import com.musthave.api.dto.ClothingResponse;
import com.musthave.api.entity.Category;
import com.musthave.api.repository.ClothingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class ClothingService {
    private final ClothingRepository repository;

    public ClothingService(ClothingRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<ClothingResponse> listByCategory(Category category) {
        return repository.findByCategoryOrderById(category).stream()
                .map(ClothingResponse::from)
                .toList();
    }
}
