package com.example.petcaring.qdrant.service;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;
import java.util.Map;

// QdrantSearchService.java
@Service
public class QdrantSearchService {

    private final EmbeddingService embeddingService;
    private final QdrantService qdrantService;

    public QdrantSearchService(EmbeddingService embeddingService, QdrantService qdrantService) {
        this.embeddingService = embeddingService;
        this.qdrantService = qdrantService;
    }

    public List<Map<String, Object>> searchByKeyword(String keyword) throws IOException {
        if (keyword == null || keyword.trim().isEmpty()) {
            return null;  // or throw exception
        }

        List<Double> embedding = embeddingService.getEmbedding(keyword);
        if (embedding == null || embedding.isEmpty()) {
            return null;
        }

        List<Float> queryVector = embedding.stream().map(Double::floatValue).toList();
        return qdrantService.searchSimilarVectors(queryVector);
    }
    public List<Map<String, Object>> hybridSearchByKeyword(String keyword) throws IOException {
        if (keyword == null || keyword.trim().isEmpty()) {
            return null;
        }

        List<Double> embedding = embeddingService.getEmbedding(keyword);
        if (embedding == null || embedding.isEmpty()) {
            return null;
        }

        List<Float> queryVector = embedding.stream().map(Double::floatValue).toList();
        return qdrantService.hybridSearch(queryVector, keyword);
    }

}

