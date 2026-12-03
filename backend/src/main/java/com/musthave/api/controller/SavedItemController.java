package com.musthave.api.controller;

import com.musthave.api.dto.ClothingResponse;
import com.musthave.api.service.SavedItemService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/me/saved")
public class SavedItemController {
    private final SavedItemService savedItemService;

    public SavedItemController(SavedItemService savedItemService) {
        this.savedItemService = savedItemService;
    }

    @GetMapping
    public List<ClothingResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return savedItemService.list(userId(jwt));
    }

    @GetMapping("/{clothingId}")
    public ClothingResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable Long clothingId) {
        return savedItemService.get(userId(jwt), clothingId);
    }

    @PostMapping("/{clothingId}")
    public ResponseEntity<Void> save(@AuthenticationPrincipal Jwt jwt, @PathVariable Long clothingId) {
        boolean created = savedItemService.save(userId(jwt), clothingId);
        return ResponseEntity.status(created ? HttpStatus.CREATED : HttpStatus.OK).build();
    }

    @DeleteMapping("/{clothingId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@AuthenticationPrincipal Jwt jwt, @PathVariable Long clothingId) {
        savedItemService.remove(userId(jwt), clothingId);
    }

    private Long userId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}
