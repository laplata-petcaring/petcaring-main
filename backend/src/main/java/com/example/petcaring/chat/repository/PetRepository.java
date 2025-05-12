package com.example.petcaring.chat.repository;

import com.example.petcaring.chat.domain.Pet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PetRepository extends JpaRepository<Pet, Long> {
    List<Pet> findByUserId(String userId);
    Optional<Pet> findByPetIdAndUserId(Long petId, String userId);
    List<Pet> findByUserIdAndRepresentTrue(String userId);
}

