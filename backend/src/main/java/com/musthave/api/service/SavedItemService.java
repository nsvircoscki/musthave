package com.musthave.api.service;

import com.musthave.api.dto.ClothingResponse;
import com.musthave.api.entity.Clothing;
import com.musthave.api.entity.SavedItem;
import com.musthave.api.repository.ClothingRepository;
import com.musthave.api.repository.SavedItemRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class SavedItemService {
    private final SavedItemRepository savedItemRepository;
    private final ClothingRepository clothingRepository;

    public SavedItemService(SavedItemRepository savedItemRepository, ClothingRepository clothingRepository) {
        this.savedItemRepository = savedItemRepository;
        this.clothingRepository = clothingRepository;
    }

    @Transactional(readOnly = true)
    public List<ClothingResponse> list(Long userId) {
        return savedItemRepository.findByIdUserIdOrderBySavedAtDesc(userId).stream()
                .map(item -> ClothingResponse.from(item.getClothing()))
                .toList();
    }

    @Transactional(readOnly = true)
    public ClothingResponse get(Long userId, Long clothingId) {
        return savedItemRepository.findById(new SavedItem.Key(userId, clothingId))
                .map(item -> ClothingResponse.from(item.getClothing()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Roupa não está nos favoritos"));
    }

    @Transactional
    public boolean save(Long userId, Long clothingId) {
        if (savedItemRepository.existsById(new SavedItem.Key(userId, clothingId))) {
            return false;
        }
        Clothing clothing = clothingRepository.findById(clothingId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Roupa não encontrada"));
        savedItemRepository.save(new SavedItem(userId, clothing));
        return true;
    }

    @Transactional
    public void remove(Long userId, Long clothingId) {
        savedItemRepository.deleteById(new SavedItem.Key(userId, clothingId));
    }
}
