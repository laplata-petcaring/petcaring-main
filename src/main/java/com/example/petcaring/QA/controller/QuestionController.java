package com.example.petcaring.QA.controller;

import com.example.petcaring.QA.domain.Question;
import com.example.petcaring.QA.dto.QuestionRequestDto;
import com.example.petcaring.QA.dto.QuestionResponseDto;
import com.example.petcaring.QA.dto.SuccessResponseDto;
import com.example.petcaring.QA.service.QuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class QuestionController {
    @Autowired
    private QuestionService questionService;

    //전체 목록 조회
    @GetMapping("/api/questions")
    public List<QuestionResponseDto> getQuestions(){
        return questionService.getQuestions();
    }

    //category 필터링 조회
    @GetMapping("/api/questions/category/{categoryKey}")
    public ResponseEntity<List<Question>> getQuestionByCategory(@PathVariable Integer categoryKey){
        List<Question> questions = questionService.getQuestionByCategory(categoryKey);
        return ResponseEntity.ok(questions);
    }

    //내 질문 조회
    @GetMapping("/api/questions/my")
    public ResponseEntity<List<Question>> getMyQuestions() {
        List<Question> myQuestions = questionService.getMyQuestions();
        return ResponseEntity.ok(myQuestions);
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
    @GetMapping("/api/question/{questionKey}")
    public ResponseEntity<Question> getQuestion(@PathVariable Integer questionKey) {
        Question question = questionService.getQuestionWithAnswer(questionKey);
        return ResponseEntity.ok(question);
    }

    //질문 수정
    @PutMapping("/api/question/{questionKey}")
    public QuestionResponseDto updateQuestion(@PathVariable Integer questionKey, @RequestBody QuestionRequestDto requestsDto) throws Exception {
        return questionService.updateQuestion(questionKey, requestsDto);
    }

    //질문 삭제
    @DeleteMapping("/api/question/{questionKey}")
    public SuccessResponseDto deleteQuestion(@PathVariable Integer questionKey) throws Exception {
         questionService.deleteQuestion(questionKey);
        return new SuccessResponseDto(true);
    }
}


