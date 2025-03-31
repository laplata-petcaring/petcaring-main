package com.example.petcaring.QA.controller;

import com.example.petcaring.QA.domain.Question;
import com.example.petcaring.QA.dto.PageableResponseDto;
import com.example.petcaring.QA.dto.QuestionPageResponseDto;
import com.example.petcaring.QA.dto.QuestionResponseDto;
import com.example.petcaring.QA.dto.SuccessResponseDto;
import com.example.petcaring.QA.service.SearchService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class SearchController {
    private final SearchService searchService;
    public SearchController(SearchService searchService) {
        this.searchService = searchService;
    }
    @GetMapping("/api/questions/keyword")
    public ResponseEntity<?> search(@RequestParam String keyword, @PageableDefault(page = 0, size = 10, sort = "modifiedAt", direction = Sort.Direction.DESC)Pageable pageable){
        //System.out.println("디코딩된 키워드: " + searchKeyword);

        Page<Question> page = searchService.findByTitleContaining(keyword, pageable);
        Page<QuestionResponseDto> responseDtos = page.map(QuestionResponseDto::new);
        PageableResponseDto response = new PageableResponseDto(responseDtos);
        //System.out.println("검색하여 불러오는 리스트 확인 = " + page.getContent());

        if(page.getContent().isEmpty()){
            return ResponseEntity.ok(new SuccessResponseDto(false));
        }else{
            return ResponseEntity.ok(response);
        }

    }
}
