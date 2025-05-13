package com.example.petcaring.Place.service;

import com.example.petcaring.Place.domain.Local;
import com.example.petcaring.Place.repository.LocalRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NearestPlaceService {

    private final LocalRepository localRepository;
    private final DistanceCalculator distanceCalculator;

    public NearestPlaceService(LocalRepository localRepository, DistanceCalculator distanceCalculator) {
        this.localRepository = localRepository;
        this.distanceCalculator = distanceCalculator;
    }

    public List<Local> findNearestPlaces(double userLatitude, double userLongitude, int limit) {
        return localRepository.findNearestLocalsWithDistance(userLatitude, userLongitude, limit);
    }
}
