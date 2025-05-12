package com.example.petcaring.Place.service;

import com.example.petcaring.Place.domain.Local;
import com.example.petcaring.Place.dto.LocalRequestDto;
import com.example.petcaring.Place.dto.LocalResponseDto;
import com.example.petcaring.Place.dto.PageResponseDto;
import com.example.petcaring.Place.repository.LocalRepository;
import com.example.petcaring.QA.dto.QuestionResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PlaceRecommendService {
    private final LocalRepository localRepository;

    public PlaceRecommendService(LocalRepository localRepository) {
        this.localRepository = localRepository;
    }

    @Transactional
    public PageResponseDto findByCategoryAndNumber(String category, Integer number, Pageable pageable) {
        Page<Local> page;

        if (number == 0) {
            page = localRepository.findByCategory(category, pageable);
        } else {
            page = localRepository.findByCategoryAndNumber(category, number, pageable);
        }

        List<LocalResponseDto> list = page.stream()
                .map(LocalResponseDto::new)
                .toList();

        return new PageResponseDto(
                list,
                page.getPageable(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()
        );
    }

//    public List<Local> recommendNearestPlaces(double userLatitude, double userLongitude) {
//        List<Local> allPetPlaces = localRepository.findAll(); // 모든 장소 정보 가져오기
//
//        return allPetPlaces.stream()
//                .map(place -> {
//                    double distance = distance(userLatitude, userLongitude, place.getLatitude(), place.getLongitude());
//                    place.setDistance(distance); // 장소 객체에 거리 정보 저장 (선택 사항)
//                    return place;
//                })
//                .sorted((p1, p2) -> Double.compare(p1.getDistance(), p2.getDistance()))
//                .limit(10)
//                .collect(Collectors.toList());
//    }

    // Haversine 공식 (위에 제시된 코드)
    public static double distance(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371; // 지구 반지름 (단위: km)

        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        double distance = R * c; // km 단위 거리 반환

        return distance;
    }
}
