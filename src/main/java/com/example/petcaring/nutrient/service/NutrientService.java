package com.example.petcaring.nutrient.service;

import com.example.petcaring.nutrient.domain.Nutrient;
import com.example.petcaring.nutrient.repository.NutrientRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NutrientService {
    private final NutrientRepository nutrientRepository;

    public NutrientService(NutrientRepository nutrientRepository) {
        this.nutrientRepository = nutrientRepository;
    }

    // name에 특정 단어(keyword)가 포함된 데이터 검색
    public List<Nutrient> searchNutrientByName(String keyword) {
        return nutrientRepository.findByNameContaining(keyword);
    }
}
