package com.example.petcaring.nutrient.repository;

import com.example.petcaring.nutrient.domain.Nutrient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NutrientRepository extends JpaRepository<Nutrient, Integer> {
    // name에 특정 단어(keyword)가 포함된 데이터 검색
    @Query("SELECT n FROM Nutrient n WHERE n.name LIKE %:keyword%") //sql의 like 검색 활용
    List<Nutrient> findByNameContaining(@Param("keyword") String keyword);
}
