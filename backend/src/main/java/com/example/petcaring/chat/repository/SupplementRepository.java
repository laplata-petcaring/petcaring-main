package com.example.petcaring.chat.repository;

import com.example.petcaring.chat.domain.Supplement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SupplementRepository extends JpaRepository<Supplement, Integer> {
    @Query("SELECT s FROM Supplement s WHERE s.pet_type LIKE %:petType%")
    List<Supplement> findByPet_typeContaining(@Param("petType") String petType);

    @Query("SELECT s FROM Supplement s WHERE s.pet_type = :petType AND (s.disease LIKE %:keyword% OR s.content LIKE %:keyword%)")
    List<Supplement> findByPetTypeAndDiseaseOrContent(@Param("petType") String petType, @Param("keyword") String keyword);

    @Query("SELECT s FROM Supplement s WHERE s.pet_type = :petType AND s.disease = '없음'")
    List<Supplement> findByPetTypeAndNoDisease(@Param("petType") String petType);

}
