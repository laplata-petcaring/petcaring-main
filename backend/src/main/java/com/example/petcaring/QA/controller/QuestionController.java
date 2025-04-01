package com.example.petcaring.QA.controller;

import com.example.petcaring.QA.domain.Question;
import com.example.petcaring.QA.dto.*;
import com.example.petcaring.QA.service.QuestionService;
import com.example.petcaring.QA.wrapper.QuestionResponseWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
public class QuestionController {
    @Autowired
    private QuestionService questionService;

    //전체 목록 조회
    @GetMapping("/api/questions")
    public ResponseEntity<PageableResponseDto> getQuestions(@PageableDefault(page = 0, size = 10, sort = "modifiedAt", direction = Sort.Direction.DESC) Pageable pageable){
        Page<QuestionResponseDto> questions = questionService.getQuestions(pageable);
        PageableResponseDto response = new PageableResponseDto(questions);
        return ResponseEntity.ok(response);
    }

    //category 필터링 조회
    @GetMapping("/api/questions/category/{categoryKey}")
    public ResponseEntity<PageableResponseDto> getQuestionByCategory(@PathVariable Integer categoryKey,
                                                                         @PageableDefault(page = 0, size = 10, sort = "modifiedAt", direction = Sort.Direction.DESC) Pageable pageable){
        Page<Question> questions = questionService.getQuestionByCategory(categoryKey, pageable);
        Page<QuestionResponseDto> responseDtos = questions.map(QuestionResponseDto::new);
        PageableResponseDto response = new PageableResponseDto(responseDtos);
        return ResponseEntity.ok(response);
    }

    //내 질문 조회
    @GetMapping("/api/question/my")
    public ResponseEntity<QuestionResponseWrapper>  getMyQuestions() {
        List<Question> myQuestions = questionService.getMyQuestions();
        List<QuestionResponseDto> responseDtos = myQuestions.stream()
                .map(QuestionResponseDto::new)
                .collect(Collectors.toList());
        // QuestionResponseWrapper로 감싸서 반환
        QuestionResponseWrapper response = new QuestionResponseWrapper(responseDtos);
        return ResponseEntity.ok(response);
    }

    //질문 작성
    @PostMapping("/api/question")
    public ResponseEntity<?> createQuestion(@RequestBody QuestionRequestDto requestsDto) {
        try {
            QuestionResponseDto response = questionService.createQuestion(requestsDto);
            return ResponseEntity.ok(response);
        } catch (QuestionService.UnauthorizedException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "로그인이 필요합니다.", "redirect", "/login"));
        }
    }

    //질문 조회
    @GetMapping("/api/questions/{questionKey}")
    public ResponseEntity<QuestionResponseWrapper> getQuestion(@PathVariable Integer questionKey) {
        Question question = questionService.getQuestionWithAnswer(questionKey);
        QuestionResponseDto responseDto = new QuestionResponseDto(question);
        QuestionResponseWrapper response = new QuestionResponseWrapper(List.of(responseDto)); // List로 감싸기
        return ResponseEntity.ok(response);
    }

    //질문 수정
    @PutMapping("/api/question/{questionKey}")
    public ResponseEntity<QuestionResponseWrapper> updateQuestion(@PathVariable Integer questionKey, @RequestBody QuestionRequestDto requestsDto) throws Exception {
        List<QuestionResponseDto> updateQuestion =  questionService.updateQuestion(questionKey, requestsDto);
        QuestionResponseWrapper response = new QuestionResponseWrapper(updateQuestion);
        return ResponseEntity.ok(response);
    }

    //질문 삭제
    @DeleteMapping("/api/question/{questionKey}")
    public SuccessResponseDto deleteQuestion(@PathVariable Integer questionKey) throws Exception {
         questionService.deleteQuestion(questionKey);
        return new SuccessResponseDto(true);
    }
}


