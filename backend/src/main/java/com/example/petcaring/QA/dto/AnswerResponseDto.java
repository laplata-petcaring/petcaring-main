package com.example.petcaring.QA.dto;

import com.example.petcaring.QA.domain.Answer;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@NoArgsConstructor
public class AnswerResponseDto {
    private Integer answerKey;
    private String content;
    private String userId;
    private String nickname;
    private Integer question;
    private LocalDateTime date;

    public AnswerResponseDto(Answer answer) {
        this.answerKey = answer.getAnswerKey();
        this.content = answer.getContent();
        this.userId = answer.getUserId();
        this.nickname = answer.getNickname();
        this.date = answer.getDate();
        this.question = answer.getQuestion();
    }
}
