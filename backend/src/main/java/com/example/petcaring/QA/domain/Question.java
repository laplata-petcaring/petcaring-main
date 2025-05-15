package com.example.petcaring.QA.domain;

import com.example.petcaring.QA.dto.QuestionRequestDto;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Entity
@Getter
@Setter
@JsonIgnoreProperties({"name"})
@NoArgsConstructor
@Table(name = "question")
@SequenceGenerator(name = "question_generator", sequenceName = "Question")
public class Question extends TimeEntity{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "questionKey")
    private Integer questionKey;

    @Column(name = "categoryKey")
    private Integer categoryKey;

    @Column(name = "title")
    private String title;

    @Column(name = "content")
    private String content;

    @Column(name = "name")
    private String name;

    @Column(name = "nickname")
    private String nickname;

    //CascadeType.REMOVE : 질문이 삭제되면 답변도 같이 삭제됨.
    //실제 db 테이블에 칼럼이 생성되지 않음. (db는 리스트나 배열을 만들 수 없음)
    @OneToMany(mappedBy = "question", cascade = CascadeType.REMOVE, fetch = FetchType.EAGER, orphanRemoval = true)
    @JsonManagedReference
    private List<Answer> answers = new ArrayList<>();

    public Question(QuestionRequestDto questionRequestDto){
        this.categoryKey= questionRequestDto.getCategoryKey();
        this.title = questionRequestDto.getTitle();
        this.content= questionRequestDto.getContent();
    }

    public void update(QuestionRequestDto requestDto){
        Optional.ofNullable(requestDto.getCategoryKey()).ifPresent(category -> this.categoryKey = category);
        Optional.ofNullable(requestDto.getTitle()).ifPresent(title -> this.title = title);
        Optional.ofNullable(requestDto.getContent()).ifPresent(content -> this.content = content);
     }
}
