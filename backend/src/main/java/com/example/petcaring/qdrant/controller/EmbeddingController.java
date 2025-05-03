package com.example.petcaring.qdrant.controller;

import com.example.petcaring.qdrant.service.EmbeddingService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class EmbeddingController {

    private final EmbeddingService embeddingService;

    public EmbeddingController(EmbeddingService embeddingService) {
        this.embeddingService = embeddingService;
    }

    @GetMapping("/api/embedding")
    public List<Double> getEmbedding(@RequestParam String text) {
        return embeddingService.getEmbedding(text);
    }
}

