//package com.example.petcaring.chat.service;
//
//import com.example.petcaring.nutrient.domain.Nutrient;
//import com.example.petcaring.nutrient.service.NutrientService;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import java.util.List;
//import java.util.stream.Collectors;
//
//@Service
//public class ChatService {
//
//    private final ChatGptService chatGptService;
//    private final NutrientService nutrientService;
//
//    @Autowired
//    public ChatService( ChatGptService chatGptService, NutrientService nutrientService) {
//        this.chatGptService = chatGptService;
//        this.nutrientService = nutrientService;
//    }
//
//
//    public String chatWithGpt(String userMessage) {
//        if (userMessage == null || userMessage.trim().isEmpty()) {
//            return "메시지를 입력해주세요!";
//        }
//
//        try {
//            // 1. ChatGPT API 호출하여 키워드 추출
//            String extractedKeyword = chatGptService.getChatGptResponse(userMessage);
//
//            // 2. DB에서 검색
//            List<Nutrient> searchResults = nutrientService.searchNutrientByName(extractedKeyword);
//
//            // 3. 검색 결과 없을 경우 처리
//            if (searchResults.isEmpty()) {
//                return "해당 키워드와 일치하는 데이터를 찾을 수 없습니다.";
//            }
//
//            // 4. 검색 결과를 자연어 응답으로 변환
//            return searchResults.stream()
//                    .map(nutrient -> String.format("이름: %s, 영양성분 함량: %s, 에너지: %d kcal, 수분: %.2f g, " +
//                                    "단백질: %.2f g, 지방: %.2f g, 탄수화물: %.2f g, 당류: %.2f g, 식이섬유: %.2f g, " +
//                                    "칼슘: %d g, 나트륨: %d g, 비타민A: %d g, 출처: 농촌진흥청(국가 표준 식품 성분표)" ,
//                            nutrient.getName(), nutrient.getContent(), nutrient.getKcal(), nutrient.getWater(),
//                            nutrient.getProtein(), nutrient.getFat(), nutrient.getCarbohydrate(), nutrient.getSugar(),
//                            nutrient.getDietary_fiber(), nutrient.getCalcium(), nutrient.getSodium(), nutrient.getVitamin()))
//                    .collect(Collectors.joining("\n"));
//
//        } catch (Exception e) {
//            e.printStackTrace();
//            return "처리 중 오류가 발생했습니다. 다시 시도해주세요.";
//        }
//    }
//}
//
