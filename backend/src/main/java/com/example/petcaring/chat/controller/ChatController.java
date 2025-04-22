package com.example.petcaring.chat.controller;

import com.example.petcaring.chat.service.GeminiService;
import com.example.petcaring.nutrient.domain.Nutrient;
import com.example.petcaring.nutrient.dto.NutrientDto;
import com.example.petcaring.nutrient.service.NutrientService;
import com.example.petcaring.user.dto.CustomUserDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
    public ResponseEntity<?> chatWithGemini(@PathVariable String keyword,
                                            @AuthenticationPrincipal CustomUserDetails userDetails) {
        String userId = userDetails.getUsername();
        String food = geminiService.getGeminiResponse(
                keyword + "라는 문장에서 식재료 키워드 딱 한단어만 추출해주세요. " +
                        "추출할 키워드가 없으면 없습니다.라고 출력해주세요."
        );

        food = food.trim().replaceAll("[^가-힣a-zA-Z0-9]", "");

        //System.out.println("정제된 추출 키워드: " + food);

        if ("없습니다".equals(food)) {
            String prompt1 = """
                당신은 반려동물 전문가입니다. 아래는 사용자가 궁금해하는 사항입니다.
                
                궁금한 사항: """ + keyword + """          
                    추가 조건:
                    - 분석 결과는 사람도 쉽게 이해할 수 있게 작성하세요.
                    - 각 문장은 별도의 문단으로 구분하고, 총 3줄로 요약하세요.
                    - 반려동물 정보를 참고해서 적절한 맞춤형 조언을 해주세요.
                    """;
            String geminiResponse3 = geminiService.getGeminiResponseWithPet(userId, prompt1
            );
            return ResponseEntity.ok(Map.of("geminiResponse", geminiResponse3));
        }
        //System.out.println("Keyword: " + keyword);
        // DB에서 해당 키워드를 포함한 데이터를 검색
        List<Nutrient> nutrients = nutrientService.searchNutrientByName(food);
        //System.out.println("검색된 데이터 개수: " + nutrients.size());
        if (nutrients.isEmpty()) {
            String prompt2 = """
                당신은 반려동물 영양학 전문가입니다. 아래는 사용자가 입력한 식재료입니다.
                
                식재료명: """ + food + """           
                    분석 기준:
                    1. 각 영양소가 사용자의 반려동물의 견종, 나이, 질병을 고려하여 어떤 영향을 미치는지 전문가 입장에서 분석하세요.
                        - 강아지는 잡식성이지만 고양이는 육식성입니다.
                        - 고양이는 타우린 성분이 꼭 필요하며, 주된 에너지원은 반드시 육식성 단백질과 지방과입니다. 탄수화물이 적은 것이 좋습니다.
                        - 고양이는  비타민 A를 꼭 보충해주어야 합니다.
                        - 강아지는 나트륨 함량이 낮은 것이 좋습니다.
                    2. 사용자의 반려동물의 견종, 나이, 질병을 고려하여 위험하거나 섭취하지 않는 것이 좋을 경우, 해당 식재료명을 **가장 먼저** 언급하고, 이름에 <span style='color:red'>색상 강조</span>를 적용하세요.
                    3. 먹어도 괜찮은 경우에는:
                       - 사용자의 반려동물의 견종, 나이, 질병을 고려하여 영양성분표에 기반하여 가장 적합한 '종류'와 '조리 방법'을 추천하세요.
                       - 추천된 '종류 + 조리방법'에 <span style='color:navy'>색상 강조</span>를 적용하세요.
                       - 껍질이나 씨가 있는 경우에 제거해야하는 지 여부도 알려주세요.
                    4. 만약 입력된 식재료 외에도 유사한 영양성분을 가진 식재료가 있다면, 사용자의 반려동물의 견종, 나이, 질병을 고려하여 1개 추천해 주세요.
                        - 단, 가장 적합한 하나의 식재료만 색상 강조해 주세요.
                        - 강아지에게 적합하지 않은 경우, 강아지가 먹을 수 있는 것으로 추천해주세요.
                        - 고양이에게 적합하지 않은 경우, 고양이가 먹을 수 있는 것으로 추천해주세요.
                    추가 조건:
                    - 분석 결과는 사람도 쉽게 이해할 수 있게 작성하세요.
                    - 각 문장은 별도의 문단으로 구분하고, 총 5줄로 요약하세요.
                    - 반려동물 정보를 참고해서 적절한 맞춤형 조언을 해주세요.
                    """;
            // DB에서 데이터가 없으면 API에 요청
            String geminiResponse1 = geminiService.getGeminiResponseWithPet(userId,prompt2);
            return ResponseEntity.ok(Map.of("geminiResponse", geminiResponse1));
        }
        else {
            String prompt3 = """
                당신은 반려동물 영양학 전문가입니다. 아래는 사용자가 입력한 식재료와 그에 대한 영양성분 정보입니다.
                
                식재료명: """ + food + """
                영양성분표:
                """ + nutrients + """
                                    
                    분석 기준:
                    1. 각 영양소가 사용자의 반려동물의 견종, 나이, 질병을 고려하여 어떤 영향을 미치는지 전문가 입장에서 분석하세요.
                        - 강아지는 잡식성이지만 고양이는 육식성입니다.
                        - 고양이는 타우린 성분이 꼭 필요하며, 주된 에너지원은 반드시 육식성 단백질과 지방과입니다. 탄수화물이 적은 것이 좋습니다.
                        - 고양이는  비타민 A를 꼭 보충해주어야 합니다.
                        - 강아지는 나트륨 함량이 낮은 것이 좋습니다.
                    2. 사용자의 반려동물의 견종, 나이, 질병을 고려하여 위험하거나 섭취하지 않는 것이 좋을 경우, 해당 식재료명을 **가장 먼저** 언급하고, 이름에 <span style='color:red'>색상 강조</span>를 적용하세요.
                    3. 먹어도 괜찮은 경우에는:
                       - 사용자의 반려동물의 견종, 나이, 질병을 고려하여 영양성분표에 기반하여 가장 적합한 '종류'와 '조리 방법'을 추천하세요.
                       - 추천된 '종류 + 조리방법'에 <span style='color:navy'>색상 강조</span>를 적용하세요.
                    4. 만약 입력된 식재료 외에도 유사한 영양성분을 가진 식재료가 있다면, 사용자의 반려동물의 견종, 나이, 질병을 고려하여 1개 추천해 주세요.
                        - 단, 가장 적합한 하나의 식재료만 색상 강조해 주세요.
                        - 강아지에게 적합하지 않은 경우, 강아지가 먹을 수 있는 것으로 추천해주세요.
                        - 고양이에게 적합하지 않은 경우, 고양이가 먹을 수 있는 것으로 추천해주세요.
                    추가 조건:
                    - 분석 결과는 사람도 쉽게 이해할 수 있게 작성하세요.
                    - 각 문장은 별도의 문단으로 구분하고, 총 3줄로 요약하세요.
                    - 반려동물 정보를 참고해서 적절한 맞춤형 조언을 해주세요.
                    """;
            String geminiResponse2 = geminiService.getGeminiResponseWithPet(userId,prompt3);
            NutrientDto responseDto = new NutrientDto(nutrients, geminiResponse2);
            return ResponseEntity.ok(responseDto);
        }
    }
}

