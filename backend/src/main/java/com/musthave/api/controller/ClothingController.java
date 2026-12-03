package com.musthave.api.controller;

import com.musthave.api.dto.ClothingResponse;
import com.musthave.api.entity.Category;
import com.musthave.api.service.ClothingService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/clothes")
public class ClothingController {
    private final ClothingService service;

    public ClothingController(ClothingService service) {
        this.service = service;
    }

    @GetMapping
    public List<ClothingResponse> list(@RequestParam Category category) {
        return service.listByCategory(category);
    }
}
