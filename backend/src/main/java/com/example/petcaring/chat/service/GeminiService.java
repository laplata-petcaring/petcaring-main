package com.example.petcaring.chat.service;

import com.example.petcaring.chat.dto.ChatRequest;
import com.example.petcaring.chat.dto.ChatResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
public class GeminiService {
    private final PetService petService;

    @Value("${google.gemini.api-url}")
    private String geminiApiUrl;

    @Value("${google.gemini.api-key}")
    private String geminiApiKey;

    @Qualifier("geminiRestTemplate")
    private final RestTemplate restTemplate;

    public String getGeminiResponse(String userMessage) {
        // Gemini에 요청 전송
        String requestUrl = geminiApiUrl + "?key=" + geminiApiKey;

        ChatRequest request = new ChatRequest(userMessage);
        ChatResponse response = restTemplate.postForObject(requestUrl, request, ChatResponse.class);

        String message = response.getCandidates().get(0).getContent().getParts().get(0).getText().toString();

        return message;
    }
    public String getGeminiResponseWithPet(String userId, String userMessage) {
        String petPrompt = petService.buildPromptFromPets(userId);

        String prompt = petPrompt + "\n\n" +
                "사용자 질문: " + userMessage;

        return getGeminiResponse(prompt);  // 기존 메서드 재사용
    }
}
