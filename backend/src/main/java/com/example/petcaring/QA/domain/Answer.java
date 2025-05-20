package com.example.petcaring.QA.domain;

import com.example.petcaring.QA.dto.AnswerRequestDto;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "answer")
@SequenceGenerator(name = "answer_generator", sequenceName = "Answer")
public class Answer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "answerKey")
    private Integer answerKey;

    @Column(name = "questionKey")
    private Integer question;

    @Column(name = "content")
    private String content;

    @Column(name = "userId")
    private String userId;

    @Column(name = "nickname")
    private String nickname;

    @CreatedDate
    @Column(name = "date", updatable = false)
    private LocalDateTime date;

    public Answer(AnswerRequestDto answerRequestDto) {
        this.content = answerRequestDto.getContent();
        this.question = answerRequestDto.getQuestionKey();
        this.date = LocalDateTime.now();
    }
}
