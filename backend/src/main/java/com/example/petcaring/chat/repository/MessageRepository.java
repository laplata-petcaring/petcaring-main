package com.example.petcaring.chat.repository;

import com.example.petcaring.chat.domain.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface MessageRepository extends JpaRepository<Message, Long> {
    Optional<Message> findFirstByUserIdAndResponseIsNotNullOrderByCreatedAtDesc(String userId);
    Optional<Message> findFirstByPet_PetIdAndResponseIsNotNullOrderByCreatedAtDesc(Long petId);
}
