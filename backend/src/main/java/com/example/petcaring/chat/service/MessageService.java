package com.example.petcaring.chat.service;

import com.example.petcaring.chat.domain.Message;
import com.example.petcaring.chat.repository.MessageRepository;
import com.example.petcaring.nutrient.domain.Nutrient;
import com.example.petcaring.nutrient.service.NutrientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class MessageService {

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private NutrientService nutrientService;
    @Autowired
    private KeywordExtractService keywordExtractService;

    public String extractNutrientName(String userId){
        Optional<Message> lastIngredientChat = messageRepository
                .findFirstByUserIdAndResponseIsNotNullOrderByCreatedAtDesc(userId);

        if (lastIngredientChat.isEmpty()) return "";
        Message lastChat = lastIngredientChat.get();
        String previousKeyword = lastChat.getMessage();
        String previousResponse = lastChat.getResponse();
        //System.out.println("이전 키워드: " +previousKeyword);
        String extractedKeyword = keywordExtractService.getIngredientKeywordFromText(previousKeyword);
        //System.out.println("추출된 키워드: " +extractedKeyword);
        if (extractedKeyword.equals("없습니다.")) {
            String extractedResponseKeyword = keywordExtractService.getIngredientKeywordFromResponse(previousResponse);
            //System.out.println("추출된 키워드 " +extractedResponseKeyword);
            return extractedResponseKeyword;
        }
        return extractedKeyword;
    }
    public String extractResponse(String userId){
        Optional<Message> lastIngredientChat = messageRepository
                .findFirstByUserIdAndResponseIsNotNullOrderByCreatedAtDesc(userId);

        if (lastIngredientChat.isEmpty()) return "";
        Message lastChat = lastIngredientChat.get();
        String previousResponse = lastChat.getResponse();
        return previousResponse;
    }

    public String buildContextualPrompt(String currentKeyword, Long petId) {
        String previousIngredientKeyword;
        Optional<Message> lastIngredientChat = messageRepository
                .findFirstByPet_PetIdAndResponseIsNotNullOrderByCreatedAtDesc(petId);

        if (lastIngredientChat.isEmpty()) return "";
        Message lastChat = lastIngredientChat.get();
        String previousKeyword = lastChat.getMessage();
        String previousResponse = lastChat.getResponse();
        System.out.println("이전 키워드: " +previousKeyword);
        previousIngredientKeyword = keywordExtractService.getIngredientKeywordFromText(previousKeyword);
        previousIngredientKeyword = previousIngredientKeyword.trim().replaceAll("[^가-힣a-zA-Z0-9]", "");
        System.out.println("추출된 키워드: " +previousIngredientKeyword);
        if ("없습니다".equals(previousIngredientKeyword)) {
            previousIngredientKeyword = keywordExtractService.getIngredientKeywordFromResponse(previousResponse);
            previousIngredientKeyword = previousIngredientKeyword.trim().replaceAll("[^가-힣a-zA-Z0-9]", "");
            //System.out.println("추출된 키워드 " +previousIngredientKeyword);
        }
        LocalDate previousDate = lastChat.getCreatedAt().toLocalDate();
        System.out.println("이전 날짜: " + previousDate);
        long daysBetween = ChronoUnit.DAYS.between(previousDate, LocalDate.now());
        System.out.println("날짜 비교: " + daysBetween);

        if (daysBetween > 2) return "";

        String timeContext;
        if (daysBetween == 0) {
            timeContext = "아까";
        } else if (daysBetween == 1) {
            timeContext = "어제";
        } else {
            timeContext = "그저께";
        }
        List<Nutrient> currentNutrients = nutrientService.searchNutrientByName(currentKeyword);
        List<Nutrient> previousNutrients = nutrientService.searchNutrientByName(previousIngredientKeyword);
        System.out.println("현재: " + currentNutrients);
        System.out.println("이전: " + previousNutrients);
        if(!currentNutrients.isEmpty() && !previousNutrients.isEmpty()){
            Set<String> currentMajorNutrients = extractMajorNutrients(currentNutrients);
            Set<String> previousMajorNutrients = extractMajorNutrients(previousNutrients);
            Set<String> common = new HashSet<>(currentMajorNutrients);
            System.out.println("common: " + common);
            common.retainAll(previousMajorNutrients);
            System.out.println("common_all: " + common);
            if (common.isEmpty()) return "";
            System.out.println("현재: " + currentMajorNutrients);
            System.out.println("이전: " + previousMajorNutrients);
            //System.out.println("결과: " + common);
            return String.format("""
            %s(%s) '%s'을 먹였다면, 두 식재료 모두 '%s' 성분이 풍부하여, 연속 섭취 시 과다섭취에 주의가 필요합니다. \n
        """,
                    timeContext, previousDate, previousIngredientKeyword, String.join(", ", common));
        }
        String currentNutrientsInfo = keywordExtractService.getIngredientKeywordFromResponse(currentKeyword);
        String previousNutrientInfo = keywordExtractService.getIngredientKeywordFromResponse(previousIngredientKeyword);
        String compareNutrient = keywordExtractService.extractMajorNutrients(previousNutrientInfo, currentNutrientsInfo);
        //previousNutrientInfo = previousNutrientInfo.trim().replaceAll("[^가-힣a-zA-Z0-9]", "");
        System.out.println("현재: " + currentNutrientsInfo);
        //System.out.println("이전: " + previousNutrientInfo);
        System.out.println("비교: " + compareNutrient);
        return String.format("""
             %s(%s) '%s'을 먹였다면, '%s'
        """, timeContext, previousDate, previousIngredientKeyword, compareNutrient);
    }
    public Set<String> extractMajorNutrients(List<Nutrient> nutrients) {
        Set<String> majorNutrients  = new HashSet<>();
        try {
            for (Nutrient nutrient : nutrients) {
                if (nutrient.getCarbohydrate() != null && nutrient.getCarbohydrate() > 15)
                    majorNutrients.add("탄수화물");

                if (nutrient.getProtein() != null && nutrient.getProtein() > 20)
                    majorNutrients.add("단백질");

                if (nutrient.getFat() != null && nutrient.getFat() > 10)
                    majorNutrients.add("지방");

                if (nutrient.getSugar() != null && nutrient.getSugar() > 10)
                    majorNutrients.add("당");

                if (nutrient.getSodium() != null && nutrient.getSodium() > 300)
                    majorNutrients.add("나트륨");
            }
        }catch (Exception e) {
            System.err.println("extractMajorNutrients() 메서드에서 예외 발생: " + e.getMessage());
            e.printStackTrace();
            return new HashSet<>();
        }

        return majorNutrients;
    }
    private Message saveQuestion(String question) {
        Message message = new Message();
        message.setMessage(question);
        return messageRepository.save(message);
    }
}
