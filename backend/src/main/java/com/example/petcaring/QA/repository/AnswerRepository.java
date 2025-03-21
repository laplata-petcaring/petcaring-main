package com.example.petcaring.QA.repository;

import com.example.petcaring.QA.domain.Answer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AnswerRepository extends JpaRepository<Answer, Integer> {
    // 댓글 작성자(name)에 의해 작성된 댓글 조회
    List<Answer> findByUserId(String userId);
    Optional<Answer> findByAnswerKey(Integer answerKey);
    void deleteByAnswerKeyAndQuestionAndUserId(Integer answerKey,Integer questionKey, String userId);
}
