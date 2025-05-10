package com.example.petcaring.chat.controller;

import com.example.petcaring.QA.service.QuestionService;
import com.example.petcaring.chat.domain.Pet;
import com.example.petcaring.chat.domain.Supplement;
import com.example.petcaring.chat.dto.ChatRequestDto;
import com.example.petcaring.chat.repository.SupplementRepository;
import com.example.petcaring.chat.service.*;
import com.example.petcaring.nutrient.domain.Nutrient;
import com.example.petcaring.nutrient.dto.NutrientDto;
import com.example.petcaring.nutrient.repository.NutrientRepository;
import com.example.petcaring.user.dto.CustomUserDetails;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.*;

@RestController
@RequiredArgsConstructor
public class MessageController {

    @Autowired
    private GeminiService geminiService;
    @Autowired
    private final SupplementService supplementService;
    @Autowired
    private SupplementRepository supplementRepository;
    @Autowired
    private PetService petService;
    @Autowired
    private KeywordExtractService keywordExtractService;
    @PostMapping("/api/chat")
    public ResponseEntity<?> askQuestion(@RequestBody ChatRequestDto chatRequestDto) throws IOException {
        Long petId = chatRequestDto.getPetId();
        String question = chatRequestDto.getQuestion();

        Object response = geminiService.getGeminiResponseWithSave(petId, question);
        if (response instanceof Map) {
            Map<?, ?> responseMap = (Map<?, ?>) response;
            if (responseMap.containsKey("response")) {
                if (responseMap.get("response") instanceof String && responseMap.containsKey("supplements") && responseMap.get("supplements") instanceof List) {
                    System.out.println("영양제 정보 포함");
                    return ResponseEntity.ok(responseMap); // {"response": "텍스트 응답", "supplements": [...]}
                } else if (responseMap.get("response") instanceof String) {
                    System.out.println("Gemini 텍스트 응답");
                    return ResponseEntity.ok(responseMap); // {"response": "텍스트 응답"}
                } else {
                    return ResponseEntity.ok(responseMap); // 기타 Map 형태의 응답
                }
            } else {
                return ResponseEntity.ok(responseMap); // "response" 키가 없는 Map 응답 처리 (예외적인 경우)
            }
        }else if (response instanceof String) {
            System.out.println("nutrient 없음");
            return ResponseEntity.ok(Map.of("response", response));// 프롬프트 응답인 경우
        } else if (response instanceof NutrientDto) {
            System.out.println("nutrient 포함");
            return ResponseEntity.ok((NutrientDto) response); // NutrientDto인 경우
        } else {
            return ResponseEntity.badRequest().body("Unexpected response from service."); // 예외 처리
        }
    }

    @PostMapping("/api/chat/supplements")
    public ResponseEntity<?> getSupplements(@RequestBody Map<String, String> payload) {
        Long petId = Long.parseLong(payload.get("petId"));
        String action = payload.get("action");

        List<Supplement> supplements = supplementService.getSupplementsByAction(petId, action);

        if (supplements == null) {
            return ResponseEntity.badRequest().body("해당하는 반려동물 정보가 없습니다.");
        }

        Map<String, Object> responseMap = new HashMap<>();
        responseMap.put("supplements", geminiService.mapSupplementsToDTO(supplements));

        if (action.equals("general_supplements")) {
            responseMap.put("response", "일반 영양제 정보입니다.");
        } else if (action.equals("disease_supplements")) {
            responseMap.put("response", "질병 영양제 정보입니다.");
        }

        return ResponseEntity.ok(responseMap);
    }
}
