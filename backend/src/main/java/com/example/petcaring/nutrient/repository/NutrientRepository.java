package com.example.petcaring.nutrient.repository;

import com.example.petcaring.nutrient.domain.Nutrient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NutrientRepository extends JpaRepository<Nutrient, Integer> {
    List<Nutrient> findByNameContaining(@Param("keyword") String keyword);
}
