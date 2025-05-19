package com.example.petcaring.chat.controller;

import com.example.petcaring.QA.service.QuestionService;
import com.example.petcaring.chat.domain.Message;
import com.example.petcaring.chat.domain.Pet;
import com.example.petcaring.chat.domain.Supplement;
import com.example.petcaring.chat.dto.ChatRequestDto;
import com.example.petcaring.chat.dto.MessageResponseDto;
import com.example.petcaring.chat.repository.SupplementRepository;
import com.example.petcaring.chat.service.*;
import com.example.petcaring.nutrient.domain.Nutrient;
import com.example.petcaring.nutrient.dto.NutrientDto;
import com.example.petcaring.nutrient.dto.NutrientIncludePrompt;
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
    private final MessageService messageService;

    @PostMapping("/api/chat")
    public ResponseEntity<?> askQuestion(@RequestBody ChatRequestDto chatRequestDto) throws IOException {
        Long petId = chatRequestDto.getPetId();
        String question = chatRequestDto.getQuestion();

        Object response = geminiService.getGeminiResponseWithSave(petId, question);
        if (response instanceof Map) {
            Map<?, ?> responseMap = (Map<?, ?>) response;
            if (responseMap.containsKey("response") && responseMap.get("response") instanceof String) {
                System.out.println("Gemini 텍스트 응답");
                return ResponseEntity.ok(responseMap); // {"response": "텍스트 응답"}
            }else if (responseMap.containsKey("supplements") && responseMap.get("supplements") instanceof List) {
                System.out.println("영양제 정보 포함");
                return ResponseEntity.ok(responseMap); // {"supplements": [...]}
            } else {
                return ResponseEntity.ok(responseMap); // "response" 키가 없는 Map 응답 처리 (예외적인 경우)
            }
        }else if (response instanceof String) {
            System.out.println("nutrient 없음");
            return ResponseEntity.ok(Map.of("response", response));// 프롬프트 응답인 경우
        } else if (response instanceof MessageResponseDto) {
            System.out.println("response와 prompt 포함");
            return ResponseEntity.ok((MessageResponseDto) response); // MessageResponseDto인 경우
        } else if (response instanceof NutrientDto) {
            System.out.println("nutrient 포함");
            return ResponseEntity.ok((NutrientDto) response); // NutrientDto인 경우
        } else if (response instanceof NutrientIncludePrompt) {
            System.out.println("nutrient와 프롬프트 포함");
            return ResponseEntity.ok((NutrientIncludePrompt) response); // NutrientIncludePrompt 경우
        }
        else {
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

        return ResponseEntity.ok(responseMap);
    }

    @GetMapping("/api/messages/today-chats")
    public ResponseEntity<List<Message>> getTodayChats(@AuthenticationPrincipal CustomUserDetails userDetails) {
        String userId = userDetails.getUsername();
        List<Message> todayChats = messageService.getTodayIngredientChats(userId);
        return ResponseEntity.ok(todayChats);
    }
    @GetMapping("/api/messages/context-prompt")
    public ResponseEntity<String> getContextPrompt(
            @RequestParam String currentKeyword,
            @RequestParam Long petId
    ) {
        String prompt = messageService.buildContextualPrompt(currentKeyword, petId);
        return ResponseEntity.ok(prompt);
    }
    @GetMapping("/api/messages/extract-nutrient")
    public ResponseEntity<String> extractNutrient(@AuthenticationPrincipal CustomUserDetails userDetails) {
        String nutrientName = messageService.extractNutrientName(userDetails.getUsername());
        return ResponseEntity.ok(nutrientName);
    }

    @GetMapping("/api/messages/extract-response")
    public ResponseEntity<String> extractResponse(@AuthenticationPrincipal CustomUserDetails userDetails) {
        String response = messageService.extractResponse(userDetails.getUsername());
        return ResponseEntity.ok(response);
    }
}
