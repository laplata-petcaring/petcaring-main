package com.example.petcaring.chat.controller;

import com.example.petcaring.chat.service.ChatService;
import com.example.petcaring.chat.service.GeminiService;
import com.example.petcaring.nutrient.domain.Nutrient;
import com.example.petcaring.nutrient.repository.NutrientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    @Autowired
    private NutrientRepository nutrientRepository;
    private final ChatService chatService;
    private final GeminiService geminiService;

    @Autowired
    public ChatController(GeminiService geminiService, ChatService chatService) {
        this.geminiService = geminiService;
        this.chatService = chatService;
    }

     //클라이언트에서 JSON 데이터를 받아 처리
//    @PostMapping
//    public String chat(@RequestBody ChatRequest chatRequest) {
//        return chatService.chatWithGpt(chatRequest.getUserMessage());
//    }

    @PostMapping("/search")
    public Object  chatWithGemini(@RequestParam String keyword) {
        // 1. MySQL DB에서 해당 키워드를 포함한 데이터를 검색
        List<Nutrient> nutrients = nutrientRepository.findByNameContaining(keyword);

        if (nutrients.isEmpty()) {
            // 2. MySQL DB에서 데이터가 없으면 Google Gemini API에 요청
            String geminiResponse = geminiService.getGeminiResponse(keyword);
            // Gemini 응답을 Map으로 반환 (필요한 필드만 추출 가능)
            Map<String, String> responseMap = new HashMap<>();
            responseMap.put("geminiResponse", geminiResponse);
            return responseMap;
        } else {
            // 3. MySQL DB에서 찾은 결과를 반환
            System.out.println(nutrients.stream()
                    .map(nutrient -> String.format("이름: %s, 영양성분 함량: %s, 에너지: %d kcal, 수분: %.2f g, " +
                                    "단백질: %.2f g, 지방: %.2f g, 탄수화물: %.2f g, 당류: %.2f g, 식이섬유: %.2f g, " +
                                    "칼슘: %d g, 나트륨: %d g, 비타민A: %d g, 출처: 농촌진흥청(국가 표준 식품 성분표)",
                            nutrient.getName(), nutrient.getContent(), nutrient.getKcal(), nutrient.getWater(),
                            nutrient.getProtein(), nutrient.getFat(), nutrient.getCarbohydrate(), nutrient.getSugar(),
                            nutrient.getDietary_fiber(), nutrient.getCalcium(), nutrient.getSodium(), nutrient.getVitamin()))
                    .collect(Collectors.joining("\n")));
            return nutrients;
        }
    }
}

