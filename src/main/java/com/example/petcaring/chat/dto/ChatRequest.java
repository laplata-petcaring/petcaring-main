package com.example.petcaring.chat.dto;

import java.util.List;
import java.util.Map;
public class ChatRequest {
    private List<Map<String, List<Map<String, String>>>> contents;

    public ChatRequest(String userMessage) {
        this.contents = List.of(
                Map.of("parts", List.of(
                        Map.of("text", userMessage)
                ))
        );
    }

    public List<Map<String, List<Map<String, String>>>> getContents() {
        return contents;
    }

    public void setContents(List<Map<String, List<Map<String, String>>>> contents) {
        this.contents = contents;
    }
}

//    private String userMessage;
//
//    public String getUserMessage() {
//        return userMessage;
//    }
//
//    public void setUserMessage(String userMessage) {
//        this.userMessage = userMessage;
//    }
//}
