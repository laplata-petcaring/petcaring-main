package com.example.petcaring.Place.repository;

import com.example.petcaring.Place.domain.Local;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;


import java.util.List;

public interface LocalRepository extends JpaRepository<Local, Integer> {
    Page<Local> findByCategory(String category, Pageable pageable);
    Page<Local> findByCategoryAndNumber(String category, Integer number, Pageable pageable);
}
