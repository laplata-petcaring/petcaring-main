//package com.example.petcaring.chat.service;
//
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Service;
//import org.springframework.web.client.RestTemplate;
//import org.springframework.http.*;
//
//import java.util.Map;
//import java.util.List;
//@Service
//public class ChatGptService {
//
//    @Value("${openai.api.key}")
//    private String openAiApiKey;
//
//    private final String API_URL = "https://api.openai.com/v1/chat/completions";
//
//    public String getChatGptResponse(String userMessage) {
//        RestTemplate restTemplate = new RestTemplate();
//
//        HttpHeaders headers = new HttpHeaders();
//        headers.setContentType(MediaType.APPLICATION_JSON);
//        headers.setBearerAuth(openAiApiKey);
//
//        Map<String, Object> requestBody = Map.of(
//                "model", "gpt-3.5-turbo",
//                "messages", List.of(
//                        Map.of("role", "assistant", "content", "You are an AI assistant that helps search nutrient information."),
//                        Map.of("role", "name", "content", userMessage)
//                ),
//                "max_tokens", 200
//        );
//
//        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
//        ResponseEntity<Map> response = restTemplate.exchange(API_URL, HttpMethod.POST, request, Map.class);
//
//        return ((Map<String, String>) ((List<?>) response.getBody().get("choices")).get(0)).get("message");
//    }
//}
//
