package com.example.petcaring.Place.controller;

import com.example.petcaring.Place.dto.PageResponseDto;
import com.example.petcaring.Place.service.PlaceRecommendService;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@RestController
public class PlaceRecommendController {
    private final PlaceRecommendService placeRecommendService;

    public PlaceRecommendController(PlaceRecommendService placeRecommendService) {
        this.placeRecommendService = placeRecommendService;
    }

    @GetMapping("/api/localInfo")
    public ResponseEntity<PageResponseDto> getLocalByCategory(
            @RequestParam String category,
            @RequestParam(defaultValue = "0") Integer number,
            @PageableDefault(page = 0, size = 6, sort = "id", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        PageResponseDto response = placeRecommendService.findByCategoryAndNumber(category, number, pageable);
        return ResponseEntity.ok(response);
    }
}
