package com.example.petcaring.chat.service;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class KeywordExtractService {
    private final RestTemplate restTemplate;

    @Value("${google.gemini.api-url}")
    private String geminiApiUrl;

    @Value("${google.gemini.api-key}")
    private String geminiApiKey;
    public String getIngredientKeywordFromText(String text) {
        String prompt = text + " 라는 문장에서 식재료 키워드 딱 한 단어만 추출해주세요. " +
                "추출할 키워드가 없으면 없습니다. 라고 출력해주세요.";
        return callGeminiApi(prompt);
    }
    public String getIngredientKeywordFromResponse(String text) {
        String textWithoutHtml = text.replaceAll("<font.*?>", "").replaceAll("</font>", "");
        String prompt = textWithoutHtml + " 라는 응답에서 추천했던 식재료 키워드 딱 한 단어만 추출해주세요. " +
                "추출할 키워드가 없으면 없습니다. 라고 출력해주세요.";
        String response = callGeminiApi(prompt);
        response = response.replaceAll("<font.*?>", "").replaceAll("</font>", "");
        return response;
    }
    public String extractMajorNutrients(String prev, String current){
        String prompt = prev + "라는 식재료와 " + current + "라는 식재료의 탄수화물, 단백질, 지방, 당, 나트륨이 100g 당 얼마나 들어있는지" +
                " 수치로 비교한 후 두 식재료에 부족하여 따로 보충해야 할 영양소가 있으면 해당하는 영양소 이름을 '보충해야할 영양소: 영양소 이름' 의 형식으로 알려주고, "+
                "두 식재료에 너무 풍부하여 과다섭취를 주의해야할 영양소가 있으면 " + "해당하는 영양소의 이름을 '주의해야할 영양소: 영양소 이름' 의 형식으로 알려주세요." +
                " 영양소 수치도 알려주지 마세요. 이외의 정보는 필요없습니다.";
        return callGeminiApi(prompt);
    }

    public String extractDisease(String disease){
        String prompt = disease + "라는 질병은  '노령, 심장, 비만, 간, 위장, 호흡기, 피부염, 신장, 비타민 결핍' 중에 어디에 해당하는 지 키워드 한단어만 출력해주세요. " +
                "어디에도 해당하지 않는다면 없음 이라고 출력해주세요.";
        return callGeminiApi(prompt);
    }

    private String callGeminiApi(String prompt) {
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
            System.err.println("Gemini API 호출 에러 (KeywordExtractor): " + e.getStatusCode() + " " + e.getResponseBodyAsString());
            return "없습니다.";
        }
        return "없습니다.";
    }
}
