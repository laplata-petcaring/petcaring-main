package com.example.petcaring.QA.repository;

import com.example.petcaring.QA.domain.Question;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Integer> {
    //수정일시 기준 내림차순으로 데이터 가져옴.
    List<Question> findAllByOrderByModifiedAtDesc(Pageable pageable);
    Page<Question> findByCategoryKey(Integer categoryKey, Pageable pageable);
    List<Question> findByName(String name);
    Optional<Question> findByQuestionKey(Integer questionKey);
    void deleteByQuestionKeyAndName(Integer questionKey, String name);
}
