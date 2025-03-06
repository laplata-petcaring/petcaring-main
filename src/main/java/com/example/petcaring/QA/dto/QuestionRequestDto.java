package com.example.petcaring.QA.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class QuestionRequestDto {
    private Integer categoryKey;
    private String title;
    private String content;
}
