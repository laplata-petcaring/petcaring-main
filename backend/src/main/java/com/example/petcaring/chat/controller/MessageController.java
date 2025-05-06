package com.example.petcaring.chat.controller;

import com.example.petcaring.QA.service.QuestionService;
import com.example.petcaring.chat.dto.ChatRequestDto;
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

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class MessageController {

    @Autowired
    private GeminiService geminiService;
    @PostMapping("/api/chat")
    public ResponseEntity<?> askQuestion(@RequestBody ChatRequestDto chatRequestDto, @AuthenticationPrincipal CustomUserDetails userDetails) throws IOException {
        String userId = userDetails.getUsername();
        String question = chatRequestDto.getQuestion();

        Object response = geminiService.getGeminiResponseWithSave(userId, question);

        if (response instanceof String) {
            System.out.println("nutrient 없음");
            return ResponseEntity.ok(Map.of("response", response));// 프롬프트 응답인 경우
        } else if (response instanceof NutrientDto) {
            System.out.println("nutrient 포함");
            return ResponseEntity.ok((NutrientDto) response); // NutrientDto인 경우
        } else {
            return ResponseEntity.badRequest().body("Unexpected response from service."); // 예외 처리
        }
    }
}
