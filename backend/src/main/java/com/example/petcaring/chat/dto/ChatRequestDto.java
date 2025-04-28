package com.example.petcaring.chat.dto;

public class ChatRequestDto {
    private String question;

    // 기본 생성자
    public ChatRequestDto() {
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }
}
