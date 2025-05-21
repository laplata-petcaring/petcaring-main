package com.example.petcaring.chat.repository;

import com.example.petcaring.chat.domain.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface MessageRepository extends JpaRepository<Message, Long> {
    // 특정 사용자의 오늘 날짜 질문과 답변 조회 (최신순)
    List<Message> findByUserIdAndResponseIsNotNullAndCreatedAtBetweenOrderByCreatedAtDesc(
            String userId, LocalDateTime start, LocalDateTime end
    );

    // 특정 반려동물의 오늘 날짜 질문과 답변 조회 (오래된순)
    List<Message> findByPet_PetIdAndResponseIsNotNullAndCreatedAtBetweenOrderByCreatedAtAsc(
            Long petId, LocalDateTime start, LocalDateTime end
    );

    // 특정 반려동물의 모든 질문과 답변 조회 (최신순) - 필요에 따라 추가
    List<Message> findByPet_PetIdAndResponseIsNotNullOrderByCreatedAtDesc(Long petId);
}
