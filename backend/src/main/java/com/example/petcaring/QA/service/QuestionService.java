package com.example.petcaring.QA.service;

import com.example.petcaring.QA.domain.Question;
import com.example.petcaring.QA.dto.QuestionRequestDto;
import com.example.petcaring.QA.dto.QuestionResponseDto;
import com.example.petcaring.QA.repository.QuestionRepository;
import com.example.petcaring.user.dto.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class QuestionService {
    @Autowired
    private QuestionRepository questionRepository;

    @Transactional(readOnly = true)
    public Page<QuestionResponseDto> getQuestions(Pageable pageable) {
        return questionRepository.findAll(pageable).map(QuestionResponseDto::new);
    }

    @Transactional
    public Page<Question> getQuestionByCategory(Integer categoryKey, Pageable pageable){
        if(categoryKey==8){
            return questionRepository.findAll(pageable);
        }
        return questionRepository.findByCategoryKey(categoryKey, pageable);
    }

    @Transactional
    public List<Question> getMyQuestions() {
        // 현재 인증된 사용자 가져오기
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        System.out.println("인증된 사용자: " + authentication.getName());
        // 사용자가 인증되지 않았거나, 익명 사용자이면 로그인 예외 발생
        if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal().equals("anonymousUser")) {
            throw new UnauthorizedException("로그인이 필요합니다.");
        }

        // 사용자 정보 가져오기
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        String name = userDetails.getUsername();
        return questionRepository.findByName(name);
    }

    @Transactional
    public QuestionResponseDto createQuestion(QuestionRequestDto requestsDto) {
        // 현재 인증된 사용자 가져오기
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        System.out.println("인증된 사용자: " + authentication.getName());
        // 사용자가 인증되지 않았거나, 익명 사용자이면 로그인 예외 발생
        if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal().equals("anonymousUser")) {
            throw new UnauthorizedException("로그인이 필요합니다.");
        }

        // 사용자 정보 가져오기
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        String userId = userDetails.getUsername();

        // 질문 객체 생성 및 저장
        Question question = new Question(requestsDto);
        question.setName(userId);
        questionRepository.save(question);

        return new QuestionResponseDto(question);
    }

    // 로그인되지 않은 사용자를 위한 예외 처리
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public static class UnauthorizedException extends RuntimeException {
        public UnauthorizedException(String message) {
            super(message);
        }
    }

    @Transactional
    public Question getQuestionWithAnswer(Integer questionKey) {
        return questionRepository.findById(questionKey).orElseThrow(
                () -> new IllegalArgumentException("게시글을 찾을 수 없습니다.")
        );
    }

    @Transactional
    public List<QuestionResponseDto> updateQuestion(Integer questionKey, QuestionRequestDto requestsDto) throws Exception {
        Question question = questionRepository.findById(questionKey).orElseThrow(
                () -> new IllegalArgumentException("아이디가 존재하지 않습니다.")
        );

        question.update(requestsDto);
        List<QuestionResponseDto> responseDtos = new ArrayList<>();
        responseDtos.add(new QuestionResponseDto(question));  // 한 개의 질문만 업데이트하므로 리스트에 한 개만 추가

        return responseDtos;
    }
    @Transactional
    public void deleteQuestion(Integer questionKey) throws Exception {
        // 현재 인증된 사용자 가져오기
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        System.out.println("인증된 사용자: " + authentication.getName());
        System.out.println("권한들: " + authentication.getAuthorities());
        // 사용자가 인증되지 않았거나, 익명 사용자이면 로그인 예외 발생
        if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal().equals("anonymousUser")) {
            throw new UnauthorizedException("로그인이 필요합니다.");
        }

        // 사용자 정보 가져오기
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        String userId = userDetails.getUsername();

        Optional<Question> question = questionRepository.findByQuestionKey(questionKey);
        if(question.isEmpty()){
            throw new IllegalArgumentException("게시글이 존재하지 않습니다." + questionKey);
        }
        Question post = question.get();
        // 게시글 작성자와 현재 로그인한 사용자가 같은지 확인
        if (!post.getName().equals(userId)) {
            boolean isAdmin = userDetails.getAuthorities().stream()
                    .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));

            if (!isAdmin) {
                throw new UnauthorizedException("본인이 작성한 게시글만 삭제할 수 있습니다.");
            }
        }
        questionRepository.deleteByQuestionKeyAndName(questionKey, userId);
    }
}
