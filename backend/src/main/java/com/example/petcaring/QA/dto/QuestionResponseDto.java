package com.example.petcaring.QA.dto;

import com.example.petcaring.QA.domain.Question;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Getter
@NoArgsConstructor
public class QuestionResponseDto {
    private Integer questionKey;
    private Integer categoryKey;
    private String title;
    private String content;

    private String name;
    private String nickname;
    private LocalDateTime date;
    private LocalDateTime modifiedAt;

    private List<AnswerResponseDto> answerList;

    public QuestionResponseDto(Question entity){
        this.questionKey=entity.getQuestionKey();
        this.categoryKey =entity.getCategoryKey();
        this.title = entity.getTitle();
        this.content=entity.getContent();
        this.name = entity.getName();
        this.nickname = entity.getNickname();
        this.date=entity.getDate();
        this.modifiedAt=entity.getModifiedAt();

        List<AnswerResponseDto> answers = entity.getAnswers().stream()
                .map(answer -> new AnswerResponseDto(answer)) // answerList의 데이터를 DTO로 변환
                .collect(Collectors.toList());

        // 리스트가 비어 있으면 [{}] 형태로 반환
        this.answerList = answers.isEmpty() ? List.of(new AnswerResponseDto()) : answers;
    }
}
