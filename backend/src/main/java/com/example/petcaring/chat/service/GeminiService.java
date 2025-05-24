package com.example.petcaring.chat.service;

import com.example.petcaring.chat.domain.Message;
import com.example.petcaring.chat.domain.Pet;
import com.example.petcaring.chat.domain.Supplement;
import com.example.petcaring.chat.dto.MessageResponseDto;
import com.example.petcaring.chat.repository.MessageRepository;
import com.example.petcaring.nutrient.domain.Nutrient;
import com.example.petcaring.nutrient.dto.NutrientDto;
import com.example.petcaring.nutrient.dto.NutrientIncludePrompt;
import com.example.petcaring.nutrient.service.NutrientService;
import com.example.petcaring.qdrant.service.QdrantSearchService;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GeminiService {
    private final PetService petService;
    private final NutrientService nutrientService;
    private final MessageRepository messageRepository;
    private final RestTemplate restTemplate;
    private final MessageService messageService;
    private final QdrantSearchService qdrantSearchService;
    private final SupplementService supplementService;

    @Value("${google.gemini.api-url}")
    private String geminiApiUrl;

    @Value("${google.gemini.api-key}")
    private String geminiApiKey;

    @Autowired
    private KeywordExtractService keywordExtractService;
    public String getGeminiResponse(String prompt) {
        // Gemini에 요청 전송
        String requestUrl = geminiApiUrl + "?key=" + geminiApiKey;
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String requestBody = String.format("{\"contents\": [{\"parts\": [{\"text\": \"%s\"}]}]}", prompt);
        HttpEntity<String> requestEntity = new HttpEntity<>(requestBody, headers);

        try {
            JsonNode responseJson = restTemplate.postForObject(requestUrl, requestEntity, JsonNode.class);
            if (responseJson != null && responseJson.has("candidates") && responseJson.get("candidates").isArray() &&
                    !responseJson.get("candidates").isEmpty() && responseJson.get("candidates").get(0).has("content") &&
                    responseJson.get("candidates").get(0).get("content").has("parts") &&
                    responseJson.get("candidates").get(0).get("content").get("parts").isArray() &&
                    !responseJson.get("candidates").get(0).get("content").get("parts").isEmpty() &&
                    responseJson.get("candidates").get(0).get("content").get("parts").get(0).has("text")) {
                return responseJson.get("candidates").get(0).get("content").get("parts").get(0).get("text").asText();
            }
        } catch (HttpClientErrorException e) {
            System.err.println("Gemini API 호출 에러: " + e.getStatusCode() + " " + e.getResponseBodyAsString());
            throw e;
        }
        return null;
    }
    public String getGeminiResponseWithPet(Long petId, String userMessage) {
        String petPrompt = petService.buildPromptForSpecificPet(petId);

        String prompt = petPrompt + "\n\n" +
                "사용자 질문: " + userMessage;

        return getGeminiResponse(prompt);  // 기존 메서드 재사용
    }
    public String getResponseHowToProvide(Long petId, String keyword){
        List<Nutrient> nutrient = nutrientService.searchNutrientByName(keyword);
        String prompt = nutrient + "를 참고하여" + keyword + "은 껍질을 벗기거나 씨를 제거하는 등과 같이 제공 방법에 대해" +
                " 2문장 이내로 간략하게 알려주세요.";
        String response = getGeminiResponseWithPet(petId, prompt);
        return response;
    }
    private String getUserIdFromPetId(Long petId) {
        Pet pet = petService.getPetById(petId);
        if (pet != null) {
            return pet.getUserId();
        }
        return null; // 또는 예외 처리
    }
    private String formatNutrientsForGemini(List<Nutrient> nutrientsList) {
        if (nutrientsList == null || nutrientsList.isEmpty()) {
            return "영양성분 정보 없음.";
        }

        StringBuilder sb = new StringBuilder();
        for (Nutrient nutrient : nutrientsList) {
            sb.append("- ").append(nutrient.getName()).append(" (").append(nutrient.getContent()).append(" 기준):\n");
            // null 체크를 통해 데이터가 없는 경우를 대비
            if (nutrient.getKcal() != null) sb.append("  칼로리: ").append(nutrient.getKcal()).append("kcal\n");
            if (nutrient.getProtein() != null) sb.append("  단백질: ").append(nutrient.getProtein()).append("g\n");
            if (nutrient.getFat() != null) sb.append("  지방: ").append(nutrient.getFat()).append("g\n");
            if (nutrient.getCarbohydrate() != null) sb.append("  탄수화물: ").append(nutrient.getCarbohydrate()).append("g\n");
            if (nutrient.getSugar() != null) sb.append("  당류: ").append(nutrient.getSugar()).append("g\n");
            if (nutrient.getDietary_fiber() != null) sb.append("  식이섬유: ").append(nutrient.getDietary_fiber()).append("g\n");
            if (nutrient.getCalcium() != null) sb.append("  칼슘: ").append(nutrient.getCalcium()).append("mg\n");
            if (nutrient.getSodium() != null) sb.append("  나트륨: ").append(nutrient.getSodium()).append("mg\n");
            if (nutrient.getVitamin() != null) sb.append("  비타민: ").append(nutrient.getVitamin()).append("mg\n"); // vitamin 필드 추가
            sb.append("\n"); // 각 Nutrient 정보 사이에 한 줄 띄기
        }
        return sb.toString();
    }
    public List<Map<String, Object>> mapSupplementsToDTO(List<Supplement> supplements) {
        return supplements.stream()
                .map(s -> {
                    Map<String, Object> supplementMap = new HashMap<>();
                    supplementMap.put("id", s.getId());
                    supplementMap.put("name", s.getName());
                    supplementMap.put("url", s.getUrl());
                    supplementMap.put("content", s.getContent());
                    supplementMap.put("pet_type", s.getPet_type());
                    supplementMap.put("disease", s.getDisease());
                    return supplementMap;
                })
                .collect(Collectors.toList());
    }
    public Object getGeminiResponseWithSave(Long petId, String keyword) throws IOException {
        Pet pet = petService.getPetById(petId); // petId로 Pet 정보 조회
        String petDisease = (pet != null) ? pet.getDisease() : null; // Pet 정보에서 disease 추출
        int petAge = pet.getAge();
        String petBreed = pet.getBreed();
        String petWeight = pet.getWeight();
        String targetPetType = supplementService.getPetTypeFromBreed(petBreed);
        boolean isSenior = supplementService.isSeniorPet(targetPetType, petAge, petWeight);
        String old = null;
        if(!isSenior){
            old = "노령";
        }
        String petInfoPrompt = String.format("이름이 %s인 반려동물은 %s 품종의 %d살, 몸무게는 %s입니다.",
                pet.getPetName() ,pet.getBreed(), pet.getAge(), pet.getWeight());
        String food = getGeminiResponse(
                keyword + "라는 문장이 먹여도 되는지 유무를 질문하는 의미나 맥락의 문장이고 문장에 명시되어 있는 식재료명이 있다면, 해당 식재료 키워드 딱 한단어만 추출해주세요. " +
                        "추출할 키워드가 없으면 없습니다.라고 출력해주세요."
        );
        String eat = getGeminiResponse(
                keyword + "라는 문장이 '그럼 뭘 먹여야 하나요?'라는 문장과 같은 의미나 맥락이라면 맞아요.만 출력하고, " +
                        "다른 맥락이나 영양제라는 키워드가 있으면 없습니다.만 출력해주세요. 그리고 문장에 명시되어 있는 식재료명이 있는 경우에도 없습니다。만 출력해주세요。"
        );
        String supplement  = getGeminiResponse(keyword + "라는 문장에서 영양제라는 키워드가 있으면 맞아요.라는 한단어만 출력하고," +
                "영양제라는 키워드가 없으면 없습니다.라는 한단어만 출력해주세요.");
        String place = getGeminiResponse(
                keyword + "라는 문장이 '어디로 놀러가야 할까요?' 또는 '장소 추천해주세요.' 라는 문장과 같은 의미나 맥락이라면 맞아요.를 출력하고, " +
                        "다른 맥락이라면 없습니다.를 출력해주세요."
        );
        food = food.trim().replaceAll("[^가-힣a-zA-Z0-9]", "");
        eat = eat.trim().replaceAll("[^가-힣a-zA-Z0-9]", "");
        supplement = supplement.trim().replaceAll("[^가-힣a-zA-Z0-9]", "");
        place = place.trim().replaceAll("[^가-힣a-zA-Z0-9]", "");
        System.out.println("푸드: " +food);
        System.out.println("잇: " +eat);
        System.out.println("영양제: " + supplement);
        System.out.println("장소 추천: " + place);

        String prompt;
        String response;

        if("맞아요".equals(place)){
            return "펫트레블 서비스를 이용해보세요! 어디로 가면 좋을 지 추천해드립니다~!";
        }

        String contextPrompt = messageService.buildContextualPrompt(food, petId);

        List<Map<String, Object>> carbohycrate = qdrantSearchService.hybridSearchByKeyword("탄수화물");
        List<String> carbo = carbohycrate.stream()
                .map(result -> (Map<String, Object>) result.get("payload"))
                .filter(Objects::nonNull)
                .map(payload -> (String) payload.get("text"))
                .filter(Objects::nonNull)
                .toList();
        List<Map<String, Object>> searchResult = qdrantSearchService.hybridSearchByKeyword("지방");
        List<String> fat = searchResult.stream()
                .map(result -> (Map<String, Object>) result.get("payload"))
                .filter(Objects::nonNull)
                .map(payload -> (String) payload.get("text"))
                .filter(Objects::nonNull)
                .toList();
        List<Map<String, Object>> protein = qdrantSearchService.hybridSearchByKeyword("단백질");
        List<String> prot = protein.stream()
                .map(result -> (Map<String, Object>) result.get("payload"))
                .filter(Objects::nonNull)
                .map(payload -> (String) payload.get("text"))
                .filter(Objects::nonNull)
                .toList();
        List<Map<String, Object>> salt = qdrantSearchService.hybridSearchByKeyword("나트륨");
        List<String> salty = salt.stream()
                .map(result -> (Map<String, Object>) result.get("payload"))
                .filter(Objects::nonNull)
                .map(payload -> (String) payload.get("text"))
                .filter(Objects::nonNull)
                .toList();
        if ("맞아요".equals(supplement)) {
            boolean hasMeaningfulDisease = false;
            String extractedKeyword = null;

            if (petDisease != null && !petDisease.trim().isEmpty()) {
                extractedKeyword = keywordExtractService.extractDisease(petDisease);
                extractedKeyword = extractedKeyword.trim().replaceAll("[^가-힣a-zA-Z0-9]", "");
                System.out.println("GeminiService - 추출 키워드: " + extractedKeyword);

                // 질병이 있고, 추출된 키워드가 null이 아니고 "없음"도 아닌 경우에만 유의미한 질병으로 간주
                if (extractedKeyword != null && !extractedKeyword.equals("없음")) {
                    hasMeaningfulDisease = true;
                }
            }

            if (hasMeaningfulDisease) {
                return Map.of(
                        "response", "어떤 종류의 영양제 정보를 원하시나요?",
                        "buttons", List.of(
                                Map.of("label", "질병 관련 영양제", "action", "disease_supplements"),
                                Map.of("label", "일반 영양제", "action", "general_supplements")
                        )
                );
            } else {

                System.out.println("GeminiService - 질병 정보 없거나 유의미한 키워드 추출 실패, 일반 영양제 바로 반환.");
                List<Supplement> generalSupplements = supplementService.generatePromptByPetId(petId);
                return Map.of("supplements", mapSupplementsToDTO(generalSupplements));
            }
        }

        String previousResponse = messageService.extractResponse(getUserIdFromPetId(petId));
        List<String> texts2 = null;
        List<String> texts3 = null;
        if ("없습니다".equals(food) && "없습니다".equals(eat) && "없습니다".equals(supplement)) {
            if (petDisease != null) {
                prompt =
                        """
                                이번 질문은: """ + keyword + """
                                당신은 반려동물 전문가입니다. 위 질문은 사용자가 궁금해하는 사항입니다. 답변에 사료 이야기는 절대 하지 마세요.
                                전체 응답 길이는 4줄 이내로 해주세요.
                                수의사와 상담하세요 와 같은 문구를 사용하지 않고 신뢰할 수 있는 내용으로만 대답해주세요.        
                                    추가 조건:
                                    - 분석 결과는 사람도 쉽게 이해할 수 있게 작성하세요.
                                    - 각 문장은 별도의 문단으로 구분하고, 총 2줄로 요약하세요.
                                """;
                response = getGeminiResponseWithPet(petId, prompt);
                return response;
            }
        }

        Message message = new Message();
        message.setUserId(getUserIdFromPetId(petId)); // petId로부터 userId를 가져오는 로직 필요
        message.setPet(petService.getPetById(petId));
        message.setMessage(keyword);
        messageRepository.save(message); // ID 자동 생성됨

        if ("맞아요".equals(eat)) {
            String previousNutrientName = messageService.extractNutrientName(getUserIdFromPetId(petId));
            System.out.println("영양성분 이름: " +previousNutrientName);
            List<Map<String, Object>> searchResults = qdrantSearchService.hybridSearchByKeyword(previousNutrientName);
            List<String> texts = searchResults.stream()
                    .map(result -> (Map<String, Object>) result.get("payload"))
                    .filter(Objects::nonNull)
                    .map(payload -> (String) payload.get("text"))
                    .filter(Objects::nonNull)
                    .toList();
            if (texts == null || texts.isEmpty()) {
                System.out.println("Qdrant 검색 결과 없음.");
                if(petDisease != null) {
                    List<Map<String, Object>> searchResults2 = qdrantSearchService.hybridSearchByKeyword(petDisease);
                    texts2 = searchResults2.stream()
                            .map(result -> (Map<String, Object>) result.get("payload"))
                            .filter(Objects::nonNull)
                            .map(payload -> (String) payload.get("text"))
                            .filter(Objects::nonNull)
                            .toList();
                }
                if(old != null){
                    List<Map<String, Object>> searchResults2 = qdrantSearchService.hybridSearchByKeyword(old);
                    texts3 = searchResults2.stream()
                            .map(result -> (Map<String, Object>) result.get("payload"))
                            .filter(Objects::nonNull)
                            .map(payload -> (String) payload.get("text"))
                            .filter(Objects::nonNull)
                            .toList();
                }
                prompt = "이번 질문은: " + """
                        당신은 반려동물 전문가입니다. 아래는 사용자의 반려동물이 먹지 못하는 식재료입니다. 답변에 사료 이야기는 절대 하지 마세요.
                        식재료명:""" + previousNutrientName +
                        """
                            답변을 제공할 때 꼭 참고할 질병 관련 내용:""" + texts2 +
                        """
                            꼭 참고할 나이가 많은 반려동물에 대한 내용""" + texts3 +
                        """
                            탄수화물 정보: """ + carbo +
                        """
                            지방 정보: """ + fat +
                        """
                            단백질 정보: """ + prot +
                        """
                            나트륨 정보: """ + salty +
                        """
                        답변을 제공할 때 꼭 참고할 반려동물 정보:""" + petInfoPrompt +
                        """
                        이전 질문에 대한 응답:""" +previousResponse + """
                            분석 기준:
                            1. 참고한 내용이 결과에 잘 나타나도록 응답을 생성하고, 입력된 식재료와 유사한 식재료가 있다면, 사용자의 반려동물의 품종, 나이, 질병, 몸무게를 고려하여 1개 추천해 주세요.
                                전체 응답 길이는 7줄 이내로 해주세요. 답변에는 사료를 절대 언급하지 마세요.
                                - 강아지에게 적합하지 않은 경우, 강아지가 먹을 수 있는 것으로 추천해주세요.
                                - 고양이에게 적합하지 않은 경우, 고양이가 먹을 수 있는 것으로 추천해주세요.
                            2. 수의사와 상담하세요 와 같은 문구를 사용하지 않고 꼭 참고할 내용에 들어있는 내용을 반영하여 대답해주세요.
                            3. **참고할 내용에서 얻은 내용을 답변에 포함할 때는 '참고한 자료에서'라는 말을 해당 내용에 붙여주세요.        
                            추가 조건:
                                - 분석 결과는 사람도 쉽게 이해할 수 있게 작성하세요.
                                - 각 문장은 별도의 문단으로 구분하고, 총 2줄로 요약하세요.
                        """;

            }else{
                if(petDisease != null) {
                    List<Map<String, Object>> searchResults2 = qdrantSearchService.hybridSearchByKeyword(petDisease);
                    texts2 = searchResults2.stream()
                            .map(result -> (Map<String, Object>) result.get("payload"))
                            .filter(Objects::nonNull)
                            .map(payload -> (String) payload.get("text"))
                            .filter(Objects::nonNull)
                            .toList();
                }
                if(old != null){
                    List<Map<String, Object>> searchResults2 = qdrantSearchService.hybridSearchByKeyword(old);
                    texts3 = searchResults2.stream()
                            .map(result -> (Map<String, Object>) result.get("payload"))
                            .filter(Objects::nonNull)
                            .map(payload -> (String) payload.get("text"))
                            .filter(Objects::nonNull)
                            .toList();
                }
                System.out.println("Qdrant 검색 결과 있음.");
                prompt = "이번 질문은: " + """
                        당신은 반려동물 전문가입니다. 아래는 사용자의 반려동물이 먹지 못하는 식재료입니다. 답변에 사료 이야기는 절대 하지 마세요.
                        식재료명:""" + previousNutrientName + """
                        이전 질문에 대한 응답:""" +previousResponse + """
                        답변을 제공할 때 꼭 참고할 식재료 관련 내용:""" + texts + """
                        답변을 제공할 때 꼭 참고할 질병 관련 내용:""" + texts2 +
                        """
                            꼭 참고할 나이가 많은 반려동물에 대한 내용""" + texts3 +
                        """
                        답변을 제공할 때 꼭 참고할 반려동물 정보:""" + petInfoPrompt +
                        """
                               탄수화물 정보: """ + carbo +
                        """
                                지방 정보: """ + fat +
                        """
                               단백질 정보: """ + prot +
                        """
                               나트륨 정보: """ + salty +
                            """                            
                            분석 기준:
                            1. 비타민 결핍증이 있는 강아지에게 비타민이 풍부한 식재료는 브로콜리, 망고, 고구마 등이 있습니다.
                            2. **참고한 내용이 결과에 잘 나타나도록 응답을 생성하고, 입력된 식재료와 유사한 식재료가 있다면, 사용자의 반려동물의 품종, 나이, 질병, 몸무게를 고려하여 1개 추천해 주세요.
                               전체 응답 길이는 7줄 이내로 해주세요. 답변에는 사료를 절대 언급하지 마세요.
                                - 강아지에게 적합하지 않은 경우, 강아지가 먹을 수 있는 것으로 추천해주세요.
                                - 고양이에게 적합하지 않은 경우, 고양이가 먹을 수 있는 것으로 추천해주세요.
                            3. 수의사와 상담하세요 와 같은 문구를 사용하지 않고 꼭 참고할 내용에 들어있는 내용을 반영하여 대답해주세요.
                            4. **참고할 내용에서 얻은 내용을 답변에 포함할 때는 '참고한 자료에서'라는 말을 해당 내용에 붙여주세요.        
                            추가 조건:
                                - 분석 결과는 사람도 쉽게 이해할 수 있게 작성하세요.
                                - 각 문장은 별도의 문단으로 구분하고, 총 2줄로 요약하세요.
                        """;

            }
            response = getGeminiResponseWithPet(petId, prompt);
            message.setResponse(response);
            messageRepository.save(message);
            return response;
        } else {
            List<Nutrient> nutrients = nutrientService.searchNutrientByName(food);
            if (nutrients.isEmpty()) {
                System.out.println("nutrient 없음.");
                List<Map<String, Object>> searchResults = qdrantSearchService.hybridSearchByKeyword(food);
                List<String> texts = searchResults.stream()
                        .map(result -> (Map<String, Object>) result.get("payload"))
                        .filter(Objects::nonNull)
                        .map(payload -> (String) payload.get("text"))
                        .filter(Objects::nonNull)
                        .toList();
                if(petDisease != null) {
                    List<Map<String, Object>> searchResults2 = qdrantSearchService.hybridSearchByKeyword(petDisease);
                    texts2 = searchResults2.stream()
                            .map(result -> (Map<String, Object>) result.get("payload"))
                            .filter(Objects::nonNull)
                            .map(payload -> (String) payload.get("text"))
                            .filter(Objects::nonNull)
                            .toList();
                }
                if(old != null){
                    List<Map<String, Object>> searchResults2 = qdrantSearchService.hybridSearchByKeyword(old);
                    texts3 = searchResults2.stream()
                            .map(result -> (Map<String, Object>) result.get("payload"))
                            .filter(Objects::nonNull)
                            .map(payload -> (String) payload.get("text"))
                            .filter(Objects::nonNull)
                            .toList();
                }
                if (texts == null || texts.isEmpty()) {
                    System.out.println("Qdrant 검색 결과 없음.");
                    prompt =
                            """
                            식재료명:""" + food +
                            """
                            답변을 제공할 때 꼭 참고할 질병 관련 내용:""" + texts2 + """
                            꼭 참고할 나이가 많은 반려동물에 대한 내용""" + texts3 +
                            """
                            이전 질문에 대한 응답:""" +previousResponse +
                            """
                                    탄수화물 정보: """ + carbo +
                            """
                                    지방 정보: """ + fat +
                            """
                                    단백질 정보: """ + prot +
                            """
                                    나트륨 정보: """ + salty +
                            """    
                            분석 기준:
                            수의사와 상담하세요 와 같은 문구를 사용하지 않고 꼭 참고할 내용에 들어있는 내용을 반영하여 대답해주세요.
                            1. **가장 먼저, 제공된 '현재 식재료 영양성분 상세 정보'의 각 수치를 '영양소 판단 기준'과 철저히 비교하여, 반려동물의 질병을 고려했을 때 해당 식재료가 적절한지/위험한지 명확하게 판단하고 언급해주세요.**                       
                                - 타우린은 고양이의 심장 기능을 유지하는 데 필수적인 영양소입니다.
                            2. **참고한 내용이 결과에 잘 나타나도록 응답을 생성하고, 사용자의 반려동물의 품종, 나이, 질병, 몸무게를 고려하여 위험하거나 섭취하지 않는 것이 좋을 경우, 해당 식재료명을 **가장 먼저** 언급해주세요.
                               그리고 적절한 하루 급여량과 급여 시 주의사항을 한문장 이내로 알려주세요. 전체 응답 길이는 8줄 이내로 해주세요. 답변에는 사료를 절대 언급하지 마세요.
                            - 강아지는 잡식성이지만 고양이는 육식성입니다.
                            - 고양이는 타우린 성분이 꼭 필요하며, 주된 에너지원은 반드시 육식성 단백질과 지방입니다. 탄수화물이 적은 것이 좋습니다.

                            추가 조건:
                            - 분석 결과는 사람도 쉽게 이해할 수 있게 작성하세요.
                            - 반려동물 정보를 참고해서 적절한 맞춤형 조언을 해주세요.
                            """;
                    System.out.println("프롬프트: " + contextPrompt);
                    if(contextPrompt.isEmpty()){
                        response = getGeminiResponseWithPet(petId, prompt);
                        message.setResponse(response);
                        messageRepository.save(message);
                        return response;
                    }

                }else {
                    System.out.println("Qdrant 검색 결과 있음.");
                    prompt =
                            """
                            식재료명:""" + food +
                            """
                            답변을 제공할 때 꼭 참고할 내용:""" + texts +
                            """
                            답변을 제공할 때 꼭 참고할 질병 관련 내용:""" + texts2 + """
                            꼭 참고할 나이가 많은 반려동물에 대한 내용""" + texts3 +
                            """
                                 탄수화물 정보: """ + carbo +
                            """
                                 지방 정보: """ + fat +
                            """
                                 단백질 정보: """ + prot +
                            """
                                나트륨 정보: """ + salty +
                            """
                            이전 질문에 대한 응답:""" +previousResponse + """    
                            분석 기준:
                            수의사와 상담하세요 와 같은 문구를 사용하지 않고 꼭 참고할 내용에 들어있는 내용을 반영하여 대답해주세요.
                            1. **가장 먼저, 제공된 '현재 식재료 영양성분 상세 정보'의 각 수치를 '영양소 판단 기준'과 철저히 비교하여, 반려동물의 질병을 고려했을 때 해당 식재료가 적절한지/위험한지 명확하게 판단하고 언급해주세요.**                       
                                - 타우린은 고양이의 심장 기능을 유지하는 데 필수적인 영양소입니다.
                            2. **참고한 내용이 결과에 잘 나타나도록 응답을 생성하고, 사용자의 반려동물의 품종, 나이, 질병, 몸무게를 고려하여 위험하거나 섭취하지 않는 것이 좋을 경우, 해당 식재료명을 **가장 먼저** 언급해주세요.
                               그리고 적절한 하루 급여량과 급여 시 주의사항을 한문장 이내로 알려주세요. 전체 응답 길이는 8줄 이내로 해주세요. 답변에는 사료를 절대 언급하지 마세요.
                            - 강아지는 잡식성이지만 고양이는 육식성입니다.
                            - 고양이는 타우린 성분이 꼭 필요하며, 주된 에너지원은 반드시 육식성 단백질과 지방입니다. 탄수화물이 적은 것이 좋습니다.
                            - 고양이는  비타민 A를 꼭 보충해주어야 합니다.
                            - 강아지는 나트륨 함량이 낮은 것이 좋습니다.
                            3. **참고할 내용에서 얻은 내용을 답변에 포함할 때는 '참고한 자료에서'라는 말을 해당 내용에 붙여주세요.
                            추가 조건:
                            - 분석 결과는 사람도 쉽게 이해할 수 있게 작성하세요.
                            - 반려동물 정보를 참고해서 적절한 맞춤형 조언을 해주세요.
                            """;
                    System.out.println("프롬프트: " + contextPrompt);
                    if(contextPrompt.isEmpty()){
                        response = getGeminiResponseWithPet(petId, prompt);
                        message.setResponse(response);
                        messageRepository.save(message);
                        return response;
                    }
                }
                response = getGeminiResponseWithPet(petId, prompt);
                message.setResponse(response);
                messageRepository.save(message);
                MessageResponseDto messageResponseDto = new MessageResponseDto(response, contextPrompt);
                return messageResponseDto;
            } else {
                System.out.println("nutrient 있음.");
                List<Map<String, Object>> searchResults = qdrantSearchService.hybridSearchByKeyword(food);
                List<String> texts = searchResults.stream()
                        .map(result -> (Map<String, Object>) result.get("payload"))
                        .filter(Objects::nonNull)
                        .map(payload -> (String) payload.get("text"))
                        .filter(Objects::nonNull)
                        .toList();
                if(petDisease != null) {
                    List<Map<String, Object>> searchResults2 = qdrantSearchService.hybridSearchByKeyword(petDisease);
                    texts2 = searchResults2.stream()
                            .map(result -> (Map<String, Object>) result.get("payload"))
                            .filter(Objects::nonNull)
                            .map(payload -> (String) payload.get("text"))
                            .filter(Objects::nonNull)
                            .toList();
                }
                if(old != null){
                    List<Map<String, Object>> searchResults2 = qdrantSearchService.hybridSearchByKeyword(old);
                    texts3 = searchResults2.stream()
                            .map(result -> (Map<String, Object>) result.get("payload"))
                            .filter(Objects::nonNull)
                            .map(payload -> (String) payload.get("text"))
                            .filter(Objects::nonNull)
                            .toList();
                }
                if (texts == null || texts.isEmpty()) {
                    System.out.println("Qdrant 검색 결과 없음.");
                    String formattedNutrients = formatNutrientsForGemini(nutrients);
                    prompt =
                            """
                            간식으로 제공할 식재료명:""" + food +
                            """
                            답변을 제공할 때 꼭 참고할 질병 관련 내용:""" + texts2 +
                            """
                            꼭 참고할 나이가 많은 반려동물에 대한 내용""" + texts3 +
                            """
                                탄수화물 정보: """ + carbo +
                            """
                                지방 정보: """ + fat +
                            """
                                단백질 정보: """ + prot +
                            """
                                나트륨 정보: """ + salty +
                                    """
                                    --- 현재 식재료 영양성분 상세 정보 ---
                                    """ + formattedNutrients + """
                            -----------------------------------
                            --- 현재 식재료 영양성분 상세 정보 ---
                            - 심장병이 있는 경우 나트륨 함량: 100g 당 50mg 이상은 위험하여 피해야합니다. 이하는 높지 않다고 판단합니다.
                            - 심장병이 없는 견묘라면 나트륨 함량이 100g당 300mg 이상은 위험합니다. 이하는 높지 않다고 판단합니다.
                            - 비만견에게는 탄수화물 함량이 15g 이하이면 적합합니다.
                            -비만이 아닌경우 탄수 화물 함량은 30g 이하이면 적합합니다.
                
                        이전 질문에 대한 응답: """ +previousResponse + """    
                            분석 기준:
                            수의사와 상담하세요 와 같은 문구를 사용하지 않고 꼭 참고할 내용에 들어있는 내용을 반영하여 대답해주세요. 그리고 전체 응답 길이는 12줄 이내로 해주세요.
                           1. **참고할 내용과 탄수화물, 지방, 단백질, 나트륨 정보가 결과에 잘 나타나도록 응답을 생성하고, 사용자의 반려동물의 품종, 나이, 질병, 몸무게를 고려하여 위험하거나 섭취하지 않는 것이 좋을 경우, 해당 식재료명을 **가장 먼저** 언급해주세요.**
                               그리고 적절한 하루 급여량과 급여 시 주의사항을 한문장 이내로 알려주세요. 답변에는 사료를 절대 언급하지 마세요.
                            - 강아지는 잡식성이지만 고양이는 육식성입니다.
                            - 고양이는 타우린 성분이 꼭 필요하며, 주된 에너지원은 반드시 육식성 단백질과 지방입니다. 탄수화물이 적은 것이 좋습니다.
                            - 고양이는  비타민 A를 꼭 보충해주어야 합니다.
                            - 강아지는 나트륨 함량이 낮은 것이 좋습니다.
                           2.  **두번째로, 제공된 '현재 식재료 영양성분 상세 정보'의 각 수치를 '영양소 판단 기준'과 철저히 비교하여, 반려동물의 질병을 고려했을 때 해당 식재료가 적절한지/위험한지 명확하게 판단하고 언급해주세요.**                       
                                - 비타민 결핍증이 있는 강아지에게 비타민이 풍부한 식재료는 브로콜리, 망고, 고구마 등이 있습니다.
                                - 타우린은 고양이의 심장 기능을 유지하는 데 필수적인 영양소입니다.
                                - 나트륨(심부전 환견/환묘): 100g 당 50mg 이상은 위험하여 피해야합니다. 
                                - 강아지가 비만인 경우에는 탄수화물이 100g 당 20g이상이면 급여하지 않는게 좋습니다. 당은 15g이상이면 급여하지 않는게 좋습니다.
                                - 비타민 A는 과다 섭취 시 중독, 관절 통증 발생 가능하고 비타민 D는 과다 섭취 시 칼슘 농도가 높아져 신장과 심장에 손상을 줄수 있고,
                                칼슘을 과다 섭취하면 신장결석 및 골격 이상을 유발합니다.
                                - 질병과 나이를 잘 고려하여 탄수화물과 지방, 단백질, 나트륨 등의 영양소 정보를 통해 위험성과 필요성을 파악하세요.
                           3. **참고할 내용에서 얻은 내용을 답변에 포함할 때는 '참고한 자료에서'라는 말을 해당 내용에 붙여주세요.
                            추가 조건:
                            - 분석 결과는 사람도 쉽게 이해할 수 있게 작성하세요.
                            - 반려동물 정보를 참고해서 적절한 맞춤형 조언을 해주세요.
                            """;
                    if(contextPrompt.isEmpty()) {
                        response = getGeminiResponseWithPet(petId, prompt);
                        message.setResponse(response);
                        messageRepository.save(message);
                        NutrientDto responseDto = new NutrientDto(nutrients, response);
                        return responseDto;
                    }
                }
                else {
                    System.out.println("Qdrant 검색 결과 있음.");
                    String formattedNutrients = formatNutrientsForGemini(nutrients);
                    prompt = """
                            간식으로 제공할 식재료명:""" + food +
                            """
                            답변을 제공할 때 꼭 참고할 내용:""" + texts +
                            """
                            답변을 제공할 때 꼭 참고할 질병 관련 내용:""" + texts2 +
                            """
                            꼭 참고할 나이가 많은 반려동물에 대한 내용""" + texts3 +
                            """
                                 탄수화물 정보: """ + carbo +
                            """
                                 지방 정보: """ + fat +
                            """
                                 단백질 정보: """ + prot +
                            """
                                나트륨 정보: """ + salty +
                            """
                            --- 현재 식재료 영양성분 상세 정보 ---
                            - 심장병이 있는 경우 나트륨 함량: 100g 당 50mg 이상은 위험하여 피해야합니다. 이하는 높지 않다고 판단합니다.
                            - 심장병이 없는 견묘라면 나트륨 함량이 100g당 300mg 이상은 위험합니다. 이하는 높지 않다고 판단합니다.
                            - 비만견에게는 탄수화물 함량이 15g 이하이면 적합합니다.
                            -비만이 아닌경우 탄수 화물 함량은 30g 이하이면 적합합니다.
                            """ + formattedNutrients + """
                
                        이전 질문에 대한 응답: """ +previousResponse + """    
                            분석 기준:
                            수의사와 상담하세요 와 같은 문구를 사용하지 않고 꼭 참고할 내용에 들어있는 내용을 반영하여 대답해주세요. 그리고 전체 응답 길이는 12줄 이내로 해주세요.
                           1. **참고할 내용과 탄수화물, 지방, 단백질, 나트륨 정보가 결과에 잘 나타나도록 응답을 생성하고, 사용자의 반려동물의 품종, 나이, 질병, 몸무게를 고려하여 위험하거나 섭취하지 않는 것이 좋을 경우, 해당 식재료명을 **가장 먼저** 언급해주세요.**
                               그리고 적절한 하루 급여량과 급여 시 주의사항을 한문장 이내로 알려주세요. 답변에는 사료를 절대 언급하지 마세요.
                            - 강아지는 잡식성이지만 고양이는 육식성입니다.
                            - 고양이는 타우린 성분이 꼭 필요하며, 주된 에너지원은 반드시 육식성 단백질과 지방입니다. 탄수화물이 적은 것이 좋습니다.
                            - 고양이는  비타민 A를 꼭 보충해주어야 합니다.
                            - 강아지는 나트륨 함량이 낮은 것이 좋습니다.
                           2.  **두번째로, 제공된 '현재 식재료 영양성분 상세 정보'의 각 수치를 '영양소 판단 기준'과 철저히 비교하여, 반려동물의 질병을 고려했을 때 해당 식재료가 적절한지/위험한지 명확하게 판단하고 언급해주세요.**                       
                                - 비타민 결핍증이 있는 강아지에게 비타민이 풍부한 식재료는 브로콜리, 망고, 고구마 등이 있습니다.
                                - 타우린은 고양이의 심장 기능을 유지하는 데 필수적인 영양소입니다.
                                - 나트륨(심부전 환견/환묘): 100g 당 50mg 이상은 위험하여 피해야합니다. 
                                - 강아지가 비만인 경우에는 탄수화물이 100g 당 20g이상이면 급여하지 않는게 좋습니다. 당은 15g이상이면 급여하지 않는게 좋습니다.
                                - 비타민 A는 과다 섭취 시 중독, 관절 통증 발생 가능하고 비타민 D는 과다 섭취 시 칼슘 농도가 높아져 신장과 심장에 손상을 줄수 있고,
                                칼슘을 과다 섭취하면 신장결석 및 골격 이상을 유발합니다.
                                - 질병과 나이를 잘 고려하여 탄수화물과 지방, 단백질, 나트륨 등의 영양소 정보를 통해 위험성과 필요성을 파악하세요.
                           3. **참고할 내용에서 얻은 내용을 답변에 포함할 때는 '참고한 자료에서'라는 말을 해당 내용에 붙여주세요.
                            추가 조건:
                            - 분석 결과는 사람도 쉽게 이해할 수 있게 작성하세요.
                            - 반려동물 정보를 참고해서 적절한 맞춤형 조언을 해주세요.
                            """;
                    if(contextPrompt.isEmpty()){
                    response = getGeminiResponseWithPet(petId, prompt);
                    message.setResponse(response);
                    messageRepository.save(message);
                    NutrientDto responseDto = new NutrientDto(nutrients, response);
                    return responseDto;

                    }
                    response = getGeminiResponseWithPet(petId, prompt);
                    message.setResponse(response);
                    messageRepository.save(message);
                    NutrientIncludePrompt responseDto = new NutrientIncludePrompt(nutrients, response, contextPrompt);
                    return responseDto;
                }
            }
        return null;
        }
    }
}
