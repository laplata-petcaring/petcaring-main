package com.example.petcaring.nutrient.controller;

import com.example.petcaring.nutrient.domain.Nutrient;
import com.example.petcaring.nutrient.service.NutrientService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/nutrients")
public class NutrientController {
    private final NutrientService nutrientService;

    public NutrientController(NutrientService nutrientService) {
        this.nutrientService = nutrientService;
    }

    // 특정 단어(keyword)를 포함한 name 데이터 검색 API
    @GetMapping("/search")
    public List<Nutrient> searchNutrients(@RequestParam String keyword) {
        return nutrientService.searchNutrientByName(keyword);
    }
}
