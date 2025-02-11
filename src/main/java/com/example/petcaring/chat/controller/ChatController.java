package com.example.petcaring.chat.controller;

import com.example.petcaring.chat.service.ChatService;
import com.example.petcaring.chat.service.GeminiService;
import com.example.petcaring.nutrient.domain.Nutrient;
import com.example.petcaring.nutrient.dto.NutrientDto;
import com.example.petcaring.nutrient.service.NutrientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    //@Autowired
    //private NutrientRepository nutrientRepository;
    private final ChatService chatService;
    private final GeminiService geminiService;
    private final NutrientService nutrientService;
    @Autowired
    public ChatController(GeminiService geminiService, ChatService chatService, NutrientService nutrientService) {
        this.geminiService = geminiService;
        this.chatService = chatService;
        this.nutrientService = nutrientService;
    }

     //클라이언트에서 JSON 데이터를 받아 처리
//    @PostMapping
//    public String chat(@RequestBody ChatRequest chatRequest) {
//        return chatService.chatWithGpt(chatRequest.getUserMessage());
//    }

    @GetMapping("/search")
    public ResponseEntity<?> chatWithGemini(@RequestParam String keyword) {
        //System.out.println("Keyword: " + keyword);
        // 1. MySQL DB에서 해당 키워드를 포함한 데이터를 검색
        List<Nutrient> nutrients = nutrientService.searchNutrientByName(keyword);
        //System.out.println("검색된 데이터 개수: " + nutrients.size());
        if (nutrients.isEmpty()) {
            // 2. MySQL DB에서 데이터가 없으면 Google Gemini API에 요청
            String geminiResponse1 = geminiService.getGeminiResponse(keyword +
                    "이 재료가 강아지와 고양이가 먹을 수 있는지 알려줘. 그리고 영양성분과 어디에 좋은지도 알려줘.");
            return ResponseEntity.ok(geminiResponse1);
        }
        else {
            String geminiResponse2 = geminiService.getGeminiResponse(nutrients + "이 영양성분표를 참고해서 " + keyword +
                    "가 강아지와 고양이가 먹을 수 있는지 알려줘. 그리고 어디에 좋은지 알려줘");
            NutrientDto responseDto = new NutrientDto(nutrients, geminiResponse2);
            return ResponseEntity.ok(responseDto);
        }
    }
}

