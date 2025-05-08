package com.example.petcaring.chat.dto;

public class ChatRequestDto {
    private String question;
    private Long petId;
    // 기본 생성자
    public ChatRequestDto() {
    }

    public String getQuestion() {
        return question;
    }

    public Long getPetId() {
        return petId;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public void setPetId(Long petId) {
        this.petId = petId;
    }
}
