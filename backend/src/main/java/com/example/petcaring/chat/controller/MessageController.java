package com.example.petcaring.chat.controller;

import com.example.petcaring.QA.service.QuestionService;
import com.example.petcaring.chat.service.GeminiService;
import com.example.petcaring.chat.service.MessageService;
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

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class MessageController {

    @Autowired
    private GeminiService geminiService;
    @PostMapping("/api/chat")
    public ResponseEntity<?> askQuestion(@RequestBody String question, @AuthenticationPrincipal CustomUserDetails userDetails) {
        String userId = userDetails.getUsername();

        Object response = geminiService.getGeminiResponseWithSave(userId, question);

        if (response instanceof String) {
            return ResponseEntity.ok(Map.of("response", response));// 프롬프트 응답인 경우
        } else if (response instanceof NutrientDto) {
            return ResponseEntity.ok((NutrientDto) response); // NutrientDto인 경우
        } else {
            return ResponseEntity.badRequest().body("Unexpected response from service."); // 예외 처리
        }
    }
}
