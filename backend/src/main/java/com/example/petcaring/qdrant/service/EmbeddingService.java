package com.example.petcaring.qdrant.service;

import com.example.petcaring.qdrant.client.EmbeddingClient;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmbeddingService {

    private final EmbeddingClient embeddingClient = new EmbeddingClient();

    public List<Double> getEmbedding(String keyword) {
        try {
            return embeddingClient.requestEmbedding(keyword);
        } catch (Exception e) {
            throw new RuntimeException("Embedding 서버 호출 실패", e);
        }
    }
}