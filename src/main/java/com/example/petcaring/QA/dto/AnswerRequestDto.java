package com.example.petcaring.QA.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AnswerRequestDto {
    private String content;
    private Integer questionKey; // 댓글이 달릴 질문의 ID
}
