package com.example.petcaring.QA.dto;

import com.example.petcaring.QA.domain.Question;
import lombok.Getter;
import org.springframework.data.domain.Page;

import java.util.List;

@Getter
public class QuestionPageResponseDto {
    private List<Question> content;
    private int totalPages;
    private long totalElements;
    private int currentPage;
    private boolean first;
    private boolean last;

    public QuestionPageResponseDto(Page<Question> page) {
        this.content = page.getContent();
        this.totalPages = page.getTotalPages();
        this.totalElements = page.getTotalElements();
        this.currentPage = page.getNumber();
        this.first = page.isFirst();
        this.last = page.isLast();
    }
}
