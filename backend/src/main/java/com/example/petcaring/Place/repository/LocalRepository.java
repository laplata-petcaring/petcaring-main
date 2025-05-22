package com.example.petcaring.Place.repository;

import com.example.petcaring.Place.domain.Local;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


import java.util.List;
//Haversine 공식을 활용한 위치 기반 거리 계산 쿼리
public interface LocalRepository extends JpaRepository<Local, Integer> {
    Page<Local> findByCategory(String category, Pageable pageable);
    Page<Local> findByCategoryAndNumber(String category, Integer number, Pageable pageable);
    @Query(value = """
        SELECT
            l.*,
            (
                6371 * acos(
                    cos(radians(:userLatitude)) * cos(radians(l.latitude)) * cos(radians(l.longitude) - radians(:userLongitude)) +
                    sin(radians(:userLatitude)) * sin(radians(l.latitude))
                )
            ) AS distance
        FROM
            local l
        ORDER BY
            distance ASC
        LIMIT :limit
        """, nativeQuery = true)
    List<Local> findNearestLocalsWithDistance(@Param("userLatitude") double userLatitude,
                                              @Param("userLongitude") double userLongitude,
                                              @Param("limit") int limit);
}
