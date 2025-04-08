package com.example.petcaring.QA.service;

import com.example.petcaring.QA.domain.Question;
import com.example.petcaring.QA.dto.QuestionResponseDto;
import com.example.petcaring.QA.repository.SearchRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SearchService {

    private final SearchRepository searchRepository;

    @Autowired
    public SearchService(SearchRepository searchRepository){
        this.searchRepository = searchRepository;
    }

    @Transactional
    public Page<Question> findByTitleContaining(String keyword, Pageable pageable){
        return searchRepository.searchByTitle(keyword, pageable);
    }
}
