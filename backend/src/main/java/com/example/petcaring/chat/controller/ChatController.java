package com.example.petcaring.chat.controller;

import com.example.petcaring.chat.service.GeminiService;
import com.example.petcaring.nutrient.domain.Nutrient;
import com.example.petcaring.nutrient.service.NutrientService;
import com.example.petcaring.user.dto.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class ChatController {
    @Autowired
    private GeminiService geminiService;
    @Autowired
    private NutrientService nutrientService;

    @GetMapping("/api/chat/search")
    public ResponseEntity<?> howToProvide(@RequestParam String keyword, @AuthenticationPrincipal CustomUserDetails userDetails) {
        String userId = userDetails.getUsername();
        String response = geminiService.getResponseHowToProvide(userId, keyword);
        List<Nutrient> nutrient= nutrientService.searchNutrientByName(keyword);
        return ResponseEntity.ok(Map.of("response", response, "nutrient", nutrient));}}