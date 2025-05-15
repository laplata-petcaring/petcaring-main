package com.example.petcaring.QA.service;

import com.example.petcaring.QA.domain.Answer;
import com.example.petcaring.QA.domain.Question;
import com.example.petcaring.QA.dto.AnswerRequestDto;
import com.example.petcaring.QA.dto.AnswerResponseDto;
import com.example.petcaring.QA.repository.AnswerRepository;
import com.example.petcaring.QA.repository.QuestionRepository;
import com.example.petcaring.user.dto.CustomUserDetails;
import com.example.petcaring.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AnswerService {
    @Autowired
    private AnswerRepository answerRepository;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private final UserRepository userRepository;

    // 댓글 작성
    @Transactional
    public AnswerResponseDto createAnswer(AnswerRequestDto requestDto){
        // 현재 인증된 사용자 가져오기
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        System.out.println("인증된 사용자: " + authentication.getName());
        // 사용자가 인증되지 않았거나, 익명 사용자이면 로그인 예외 발생
        if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal().equals("anonymousUser")) {
            throw new QuestionService.UnauthorizedException("로그인이 필요합니다.");
        }
        // 질문 존재 여부 확인
        Question question = questionRepository.findById(requestDto.getQuestionKey())
                .orElseThrow(() -> new IllegalArgumentException("해당 질문이 존재하지 않습니다."));

        // 사용자 정보 가져오기
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        String userId = userDetails.getUsername();
        String nickname = userDetails.getNickname();
        // 답변 생성 및 저장
        Answer answer = new Answer(requestDto);
        answer.setUserId(userId);  // User 객체를 할당
        answer.setNickname(nickname);
        System.out.println("현재 로그인한 사용자: " + answer.getUserId());
        answerRepository.save(answer);

        return new AnswerResponseDto(answer);
    }

    // 로그인되지 않은 사용자를 위한 예외 처리
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public static class UnauthorizedException extends RuntimeException {
        public UnauthorizedException(String message) {
            super(message);
        }
    }

    @Transactional
    public List<Answer> getMyAnswers() {
        // 현재 인증된 사용자 가져오기
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        System.out.println("인증된 사용자: " + authentication.getName());
        // 사용자가 인증되지 않았거나, 익명 사용자이면 로그인 예외 발생
        if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal().equals("anonymousUser")) {
            throw new QuestionService.UnauthorizedException("로그인이 필요합니다.");
        }

        // 사용자 정보 가져오기
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        String userId = userDetails.getUsername();
        return answerRepository.findByUserId(userId);
    }

    // 댓글 삭제
    @Transactional
    public void deleteAnswer(Integer questionKey, Integer answerKey) throws Exception {
        // 현재 인증된 사용자 가져오기
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        System.out.println("인증된 사용자: " + authentication.getName());
        // 사용자가 인증되지 않았거나, 익명 사용자이면 로그인 예외 발생
        if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal().equals("anonymousUser")) {
            throw new QuestionService.UnauthorizedException("로그인이 필요합니다.");
        }

        // 사용자 정보 가져오기
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        String userId = userDetails.getUsername();

        Optional<Question> question = questionRepository.findByQuestionKey(questionKey);
        if(question.isEmpty()){
            throw new IllegalArgumentException("게시글이 존재하지 않습니다." + questionKey);
        }

        Optional<Answer> answer = answerRepository.findByAnswerKey(answerKey);
        if(answer.isEmpty()){
            throw new IllegalArgumentException("댓글이 존재하지 않습니다." + questionKey);
        }

        Answer comment = answer.get();
        // 댓글 작성자와 현재 로그인한 사용자가 같은지 확인
        if (!comment.getUserId().equals(userId)) {
            throw new AnswerService.UnauthorizedException("본인이 작성한 댓글만 삭제할 수 있습니다.");
        }
        answerRepository.deleteByAnswerKeyAndQuestionAndUserId(answerKey, questionKey, userId);
    }


}
