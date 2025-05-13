package com.example.petcaring.Place.controller;

import com.example.petcaring.Place.domain.Local;
import com.example.petcaring.Place.dto.UserLocationDto;
import com.example.petcaring.Place.service.NearestPlaceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class NearestPlaceController {

    private final NearestPlaceService nearestPlaceService;

    public NearestPlaceController(NearestPlaceService nearestPlaceService) {
        this.nearestPlaceService = nearestPlaceService;
    }

    @PostMapping("/api/nearest-places")
    public ResponseEntity<List<Local>> getNearestPlaces(@RequestBody UserLocationDto request) {
        List<Local> nearestPlaces = nearestPlaceService.findNearestPlaces(
                request.getLatitude(),
                request.getLongitude(),
                5 // 조회할 장소 개수
        );
        return ResponseEntity.ok(nearestPlaces);
    }
}
