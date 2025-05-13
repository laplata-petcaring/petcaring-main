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
}
