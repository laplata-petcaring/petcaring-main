package com.example.petcaring.chat.controller;

import com.example.petcaring.chat.service.GeminiService;
import com.example.petcaring.nutrient.domain.Nutrient;
import com.example.petcaring.nutrient.dto.NutrientDto;
import com.example.petcaring.nutrient.service.NutrientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final GeminiService geminiService;
    private final NutrientService nutrientService;
    @Autowired
    public ChatController(GeminiService geminiService, NutrientService nutrientService) {
        this.geminiService = geminiService;
        this.nutrientService = nutrientService;
    }

     //클라이언트에서 JSON 데이터를 받아 처리
//    @PostMapping
//    public String chat(@RequestBody ChatRequest chatRequest) {
//        return chatService.chatWithGpt(chatRequest.getUserMessage());
//    }

    @GetMapping("/search/{keyword}")
    public ResponseEntity<?> chatWithGemini(@PathVariable String keyword) {
        String food = geminiService.getGeminiResponse(
                keyword + "라는 문장에서 식재료 키워드 딱 한단어만 추출해주세요. " +
                        "추출할 키워드가 없으면 없습니다.라고 출력해주세요."
        );

        food = food.trim().replaceAll("[^가-힣a-zA-Z0-9]", "");

        System.out.println("정제된 추출 키워드: " + food);

        if ("없습니다".equals(food)) {
            String geminiResponse3 = geminiService.getGeminiResponse(keyword +
                    "에 대한 출처가 신뢰할 수 있는 정보만 정확하게 알려줘야 해. 당신은 반려동물 전문가이며" +
                    "실제 반려동물 전문가나 수의사처럼 알려줘." + "내용은 사람들이 이해하기 쉽게 글을 나열하지 말고 " +
                    "가독성이 좋은 방식을 사용해서 총 3줄 요약해줘. 각 문장은 문단으로 나눠줘."
            );
            return ResponseEntity.ok(Map.of("geminiResponse", geminiResponse3));
        }
        //System.out.println("Keyword: " + keyword);
        // DB에서 해당 키워드를 포함한 데이터를 검색
        List<Nutrient> nutrients = nutrientService.searchNutrientByName(food);
        //System.out.println("검색된 데이터 개수: " + nutrients.size());
        if (nutrients.isEmpty()) {
            // DB에서 데이터가 없으면 API에 요청
            String geminiResponse1 = geminiService.getGeminiResponse(food +
                    "이 재료가 강아지와 고양이가 먹을 수 있는지 그리고 영양성분과 어디에 좋은지 " +
                    "당신은 반려동물 전문가로서 실제 반려동물 전문가나 수의사처럼 알려줘. " +
                    "위험하거나 먹지 않는 것이 좋은 재료인 경우에 가장 먼저 나오는 식재료 이름 한개만 빨간색으로 해줘." +
                    "먹어도 괜찮다면 반려동물에게 가장 적합한 종류와 조리방법을 추천해줘! " +
                    "위 추천 식재료 단어만 글씨색깔을 남색으로 해줘. " +
                    "내용은 사람들이 이해하기 쉽게  글을 나열하지 말고 " +
                    "가독성이 좋은 방식을 사용해서 총 5줄 요약하고 각 문장은 문단으로 나눠줘."
            );
            return ResponseEntity.ok(Map.of("geminiResponse", geminiResponse1));
        }
        else {
            String geminiResponse2 = geminiService.getGeminiResponse(nutrients +
                    "이 영양성분표의 각 영야성분의 수치를 반려동물 전문가의 역할로서 분석하고 " +
                    "위험하거나 먹지 않는 것이 좋은 재료인 경우에 가장 먼저 나오는 식재료 이름 한개만 빨간색으로 해줘." +
                    "먹어도 괜찮다면 영양 성분표에 나온 종류와 조리 방법을 보고 반려동물에게 가장 적합한 종류와 조리방법을 추천해줘! " +
                    "반려동물에게 가장 적합한 종류와 조리방법을 표현한 단어만 글씨색깔을 남색으로 해줘. 이 내용은 문단을 나눠줘. 그리고 " +
                    food + "가 강아지와 고양이가 먹을 수 있는지 그리고 어디에 좋은지 " +
                    "당신은 반려동물 전문가로서 실제 반려동물 전문가나 수의사처럼 알려줘. " +
                    "내용은 사람들이 이해하기 쉽게  글을 나열하지 말고 " +
                    "가독성이 좋은 방식을 사용해서 총 3줄로 요약하고 각 문장은 문단으로 나눠줘.");
            NutrientDto responseDto = new NutrientDto(nutrients, geminiResponse2);
            return ResponseEntity.ok(responseDto);
        }
    }
}

