package com.example.petcaring.QA.controller;

import com.example.petcaring.QA.domain.Answer;
import com.example.petcaring.QA.dto.AnswerRequestDto;
import com.example.petcaring.QA.dto.AnswerResponseDto;
import com.example.petcaring.QA.dto.SuccessResponseDto;
import com.example.petcaring.QA.service.AnswerService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class AnswerController {

    @Autowired
    private AnswerService answerService;

    //내 댓글 조회
    @GetMapping("/api/answers/my")
    public ResponseEntity<List<Answer>> getMyAnswers() {
        List<Answer> myAnswers = answerService.getMyAnswers();
        return ResponseEntity.ok(myAnswers);
    }
    // 댓글 작성
    @PostMapping("/api/question/{questionKey}/answer")
    public ResponseEntity<?> createAnswer(@RequestBody AnswerRequestDto requestDto) {
        try{
            AnswerResponseDto responseDto = answerService.createAnswer(requestDto);
            return ResponseEntity.ok(responseDto);
        }catch (AnswerService.UnauthorizedException e){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "로그인이 필요합니다.", "redirect", "/login"));
        }

    }

    // 댓글 삭제
    @DeleteMapping("/api/question/{questionKey}/answer/{answerKey}")
    public SuccessResponseDto deleteAnswer(@PathVariable Integer questionKey, @PathVariable Integer answerKey) throws Exception {
        answerService.deleteAnswer(questionKey, answerKey);
        return new SuccessResponseDto(true);
    }
}
