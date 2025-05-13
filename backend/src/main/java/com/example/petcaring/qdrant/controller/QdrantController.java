package com.example.petcaring.qdrant.controller;

import com.example.petcaring.qdrant.service.EmbeddingService;
import com.example.petcaring.qdrant.service.QdrantSearchService;
import com.example.petcaring.qdrant.service.QdrantService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class QdrantController {

    private final QdrantService qdrantService;
    private final EmbeddingService embeddingService;
    private final QdrantSearchService qdrantSearchService;

    @PostMapping("/qdrant/search")
    public ResponseEntity<?> search(@RequestParam String keyword) throws IOException {
        List<Map<String, Object>> searchResults = qdrantSearchService.searchByKeyword(keyword);
        if (searchResults == null) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Failed to search Qdrant"));
        }
        return ResponseEntity.ok(Map.of("results", searchResults));
    }

    @PostMapping("/qdrant/hybridSearch")
    public ResponseEntity<?> hybridSearch(@RequestParam String keyword) throws IOException {
        List<Map<String, Object>> searchResults = qdrantSearchService.hybridSearchByKeyword(keyword);
        if (searchResults == null) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Failed to search Qdrant"));
        }
        return ResponseEntity.ok(Map.of("results", searchResults));
    }
    @GetMapping("/qdrant/search")
    public ResponseEntity<?> getSearch(@RequestParam String keyword) throws IOException {
        if (keyword == null || keyword.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "keyword is required"));
        }

        List<Double> embedding = embeddingService.getEmbedding(keyword);
        if (embedding == null || embedding.isEmpty()) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Failed to get embedding"));
        }

        List<Float> queryVector = embedding.stream().map(Double::floatValue).toList();
        List<Map<String, Object>> searchResults = qdrantService.searchSimilarVectors(queryVector);

        if (searchResults == null) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Failed to search Qdrant"));
        }

        return ResponseEntity.ok(Map.of("results", searchResults));
    }
}