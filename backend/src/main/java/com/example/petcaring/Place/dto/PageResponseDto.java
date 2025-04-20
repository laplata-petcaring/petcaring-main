package com.example.petcaring.Place.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.data.domain.Pageable;

import java.util.List;

@Getter
@AllArgsConstructor
public class PageResponseDto {
    private List<LocalResponseDto> list;
    private Pageable pageable;
    private long totalElements;
    private int totalPages;
    private boolean last;
}
