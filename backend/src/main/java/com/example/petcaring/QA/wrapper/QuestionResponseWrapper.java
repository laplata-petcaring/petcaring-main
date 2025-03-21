package com.example.petcaring.QA.wrapper;

import com.example.petcaring.QA.dto.QuestionResponseDto;

import java.util.List;

public class QuestionResponseWrapper {
    private List<QuestionResponseDto> question;

    public QuestionResponseWrapper(List<QuestionResponseDto> question) {
        this.question = question;
    }

    public List<QuestionResponseDto> getQuestion() {
        return question;
    }

    public void setQuestion(List<QuestionResponseDto> question) {
        this.question = question;
    }
}
