package com.example.petcaring.QA.dto;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

@Getter
@Setter
public class PageableResponseDto {
    private List<QuestionResponseDto> question;
    private Pageable pageable;
    private long totalElements;
    private int totalPages;
    private boolean last;

    public PageableResponseDto(Page<QuestionResponseDto> questions){
        this.question = questions.getContent();
        this.pageable = questions.getPageable();
        this.totalElements = questions.getTotalElements();
        this.totalPages = questions.getTotalPages();
        this.last = questions.isLast();
    }
}
