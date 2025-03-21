package com.example.petcaring.nutrient.dto;

import com.example.petcaring.nutrient.domain.Nutrient;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class NutrientDto {
    private List<Nutrient> nutrients;  // MySQL 검색 결과
    private String geminiResponse;     // Gemini API 응답
}
