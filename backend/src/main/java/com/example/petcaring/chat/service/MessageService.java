package com.example.petcaring.chat.service;

import com.example.petcaring.chat.domain.Message;
import com.example.petcaring.chat.repository.MessageRepository;
import com.example.petcaring.nutrient.domain.Nutrient;
import com.example.petcaring.nutrient.service.NutrientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class MessageService {

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private NutrientService nutrientService;
    @Autowired
    private KeywordExtractService keywordExtractService;

    public List<Message> getTodayIngredientChats(String userId) {
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.plusDays(1).atStartOfDay();
        return messageRepository.findByUserIdAndResponseIsNotNullAndCreatedAtBetweenOrderByCreatedAtDesc(
                userId, startOfDay, endOfDay
        );
    }

    public String extractNutrientName(String userId){
        List<Message> todayChats = getTodayIngredientChats(userId);
        if (todayChats.isEmpty()) return "";

        // 가장 최근 질문-답변 쌍 사용 (원래 로직 유지)
        Message lastChat = todayChats.get(0);
        String previousKeyword = lastChat.getMessage();
        String previousResponse = lastChat.getResponse();

        String extractedKeyword = keywordExtractService.getIngredientKeywordFromText(previousKeyword);
        if (extractedKeyword.equals("없습니다.")) {
            String extractedResponseKeyword = keywordExtractService.getIngredientKeywordFromResponse(previousResponse);
            return extractedResponseKeyword;
        }
        return extractedKeyword;
    }
    public String extractResponse(String userId){
        List<Message> todayChats = getTodayIngredientChats(userId);
        if (todayChats.isEmpty()) return "";

        // 가장 최근 답변 사용 (원래 로직 유지)
        Message lastChat = todayChats.get(0);
        return lastChat.getResponse();
    }

    public String buildContextualPrompt(String currentKeyword, Long petId) {
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime endOfDay = today.plusDays(1).atStartOfDay();
        List<Message> todayChats = messageRepository.findByPet_PetIdAndResponseIsNotNullAndCreatedAtBetweenOrderByCreatedAtAsc(
                petId, startOfDay, endOfDay
        );

        if (todayChats.isEmpty()) return "";

        List<String> previousIngredientKeywords = new ArrayList<>();
        for (Message chat : todayChats) {
            String previousKeyword = chat.getMessage();
            String response = chat.getResponse();

            // 부정적인 응답이 포함되어 있는지 확인
            boolean isNegativeResponse = true;
            if (response != null) {
                String lowerCaseResponse = response.toLowerCase();
                if (lowerCaseResponse.contains("됩니다") ||
                        lowerCaseResponse.contains("좋습니다")||
                        lowerCaseResponse.contains("적절합니다")) {
                    isNegativeResponse = false;
                }
            }
            if (!isNegativeResponse) {
                String extractedKeyword = keywordExtractService.getIngredientKeywordFromText(previousKeyword);
                extractedKeyword = extractedKeyword.trim().replaceAll("[^가-힣a-zA-Z0-9]", "");
                if ("없습니다".equals(extractedKeyword)) {
                    extractedKeyword = keywordExtractService.getIngredientKeywordFromResponse(chat.getResponse());
                    extractedKeyword = extractedKeyword.trim().replaceAll("[^가-힣a-zA-Z0-9]", "");
                }
                if (!extractedKeyword.isEmpty() && !"없습니다".equals(extractedKeyword)) {
                    previousIngredientKeywords.add(extractedKeyword);
                }
            }
        }

        if (previousIngredientKeywords.isEmpty()) {
            return ""; // 오늘 먹인 이력이 없음
        }

        List<Nutrient> currentNutrients = nutrientService.searchNutrientByName(currentKeyword);
        List<Set<String>> previousMajorNutrientsList = new ArrayList<>();

        for (String prevKeyword : previousIngredientKeywords) {
            List<Nutrient> previousNutrients = nutrientService.searchNutrientByName(prevKeyword);
            if (!previousNutrients.isEmpty()) {
                previousMajorNutrientsList.add(extractMajorNutrients(previousNutrients));
            }
        }
        System.out.println("현재 영양소 리스트: " + currentNutrients);
        System.out.println("이전 영양소 리스트: " + previousMajorNutrientsList);
        if (!currentNutrients.isEmpty() && !previousMajorNutrientsList.isEmpty()) {
            Set<String> currentMajorNutrients = extractMajorNutrients(currentNutrients);
            Set<String> allCommonNutrients = new HashSet<>(currentMajorNutrients);
            boolean first = true;

            for (Set<String> prevNutrients : previousMajorNutrientsList) {
                if (first) {
                    allCommonNutrients.retainAll(prevNutrients);
                    first = false;
                } else {
                    Set<String> tempCommon = new HashSet<>(currentMajorNutrients);
                    tempCommon.retainAll(prevNutrients);
                    allCommonNutrients.addAll(tempCommon); // 모든 이전 식재료와 현재 식재료의 공통 성분 누적
                }
            }

            if (!allCommonNutrients.isEmpty()) {
                String previousIngredientsStr = String.join(", ", previousIngredientKeywords);
                return String.format("""
                    아까 '%s'를 먹였다면, '%s'를 연속 섭취 시 '%s' 성분의 과다 섭취에 주의가 필요합니다.
                """, previousIngredientsStr, currentKeyword, String.join(", ", allCommonNutrients));
            }
        }

        // 이전 로직 (최근 섭취와 비교) - 필요하다면 활성화
        Optional<Message> lastChatOptional = todayChats.stream().findFirst();
        if (lastChatOptional.isPresent()) {
            Message lastChat = lastChatOptional.get();
            String previousIngredientKeyword = keywordExtractService.getIngredientKeywordFromText(lastChat.getMessage());
            if ("없습니다".equals(previousIngredientKeyword)) {
                previousIngredientKeyword = keywordExtractService.getIngredientKeywordFromResponse(lastChat.getResponse());
            }
            String currentNutrientsInfo = keywordExtractService.getIngredientKeywordFromResponse(currentKeyword);
            String previousNutrientInfo = keywordExtractService.getIngredientKeywordFromResponse(previousIngredientKeyword);
            String compareNutrient = keywordExtractService.extractMajorNutrients(previousNutrientInfo, currentNutrientsInfo);

            return String.format("""
                 아까 '%s'을 먹였다면, 질문을 주신 '%s'과 비교했을 때, \n '%s'
            """, previousIngredientKeyword, currentKeyword, compareNutrient);
        }

        return ""; // 오늘 먹인 이력이 없거나 비교할 정보가 없음
    }
    public Set<String> extractMajorNutrients(List<Nutrient> nutrients) {
        Set<String> majorNutrients  = new HashSet<>();
        try {
            for (Nutrient nutrient : nutrients) {
                if (nutrient.getCarbohydrate() != null && nutrient.getCarbohydrate() > 20)
                    majorNutrients.add("탄수화물");

                if (nutrient.getProtein() != null && nutrient.getProtein() > 20)
                    majorNutrients.add("단백질");

                if (nutrient.getFat() != null && nutrient.getFat() > 10)
                    majorNutrients.add("지방");

                if (nutrient.getSugar() != null && nutrient.getSugar() > 15)
                    majorNutrients.add("당");

                if (nutrient.getSodium() != null && nutrient.getSodium() > 300)
                    majorNutrients.add("나트륨");
                if(nutrient.getCalcium() != null && nutrient.getCalcium() >300)
                    majorNutrients.add("칼슘");
                if (nutrient.getPotassium() != null && nutrient.getPotassium() > 15)
                    majorNutrients.add("칼륨");
            }
        }catch (Exception e) {
            System.err.println("extractMajorNutrients() 메서드에서 예외 발생: " + e.getMessage());
            e.printStackTrace();
            return new HashSet<>();
        }

        return majorNutrients;
    }
}
