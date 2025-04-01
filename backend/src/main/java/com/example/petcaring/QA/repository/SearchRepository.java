package com.example.petcaring.QA.repository;

import com.example.petcaring.QA.domain.Question;
import com.example.petcaring.QA.dto.QuestionResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SearchRepository extends JpaRepository<Question, Integer> {
    @Query(value = "SELECT * FROM Question q WHERE q.title LIKE CONCAT('%', :keyword, '%') ORDER BY q.date DESC",
            countQuery = "SELECT count(*) FROM Question q WHERE q.title LIKE CONCAT('%', :keyword, '%')",
            nativeQuery = true)
    Page<Question> searchByTitle(@Param("keyword") String keyword, Pageable pageable);

}
