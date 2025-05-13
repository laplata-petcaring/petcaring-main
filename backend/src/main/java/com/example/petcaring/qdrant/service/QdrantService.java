package com.example.petcaring.qdrant.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class QdrantService {

    private static final Logger logger = LoggerFactory.getLogger(QdrantService.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${embedding.server.url}")
    private String embeddingServerUrl;

    public List<Map<String, Object>> searchSimilarVectors(List<Float> queryVector) throws IOException {
        try (CloseableHttpClient client = HttpClients.createDefault()) {
            HttpPost post = new HttpPost(embeddingServerUrl + "/search_qdrant");
            post.setHeader("Content-Type", ContentType.APPLICATION_JSON.toString());

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("query_vector", queryVector);
            requestBody.put("limit", 8); // 유사도 top 10 결과
            requestBody.put("vector_name", "petcaring_vector");

            post.setEntity(new StringEntity(objectMapper.writeValueAsString(requestBody), ContentType.APPLICATION_JSON));

            return client.execute(post, response -> {
                int statusCode = response.getCode();
                org.apache.hc.core5.http.HttpEntity entity = response.getEntity();

                if (statusCode == org.apache.hc.core5.http.HttpStatus.SC_OK && entity != null) {
                    JsonNode root = objectMapper.readTree(entity.getContent());
                    if (root.has("results")) {
                        List<Map<String, Object>> results = new ArrayList<>();
                        root.get("results").elements().forEachRemaining(node -> {
                            Map<String, Object> result = new HashMap<>();
//                            if (node.has("id")) result.put("id", node.get("id").asText());
//                            if (node.has("score")) result.put("score", node.get("score").floatValue());
                            if (node.has("payload")) {
                                Map<String, Object> payloadMap = objectMapper.convertValue(node.get("payload"), Map.class);
                                result.put("payload", payloadMap);
                            }
                            results.add(result);
                        });
                        return results;
                    }
                } else {
                    logger.error("Error searching Qdrant via Flask. Status: {}, Body: {}",
                            statusCode,
                            entity != null ? new String(entity.getContent().readAllBytes()) : null);
                }
                return new ArrayList<>(); // 빈 리스트 반환 (null 대신)
            });
        } catch (IOException e) {
            logger.error("Error during Qdrant search request to Flask: {}", e.getMessage());
            throw e; // 예외를 상위로 전달하여 적절히 처리할 수 있도록 함
        }
    }

    public List<Map<String, Object>> hybridSearch(List<Float> queryVector, String keyword) throws IOException {
        try (CloseableHttpClient client = HttpClients.createDefault()) {
            HttpPost post = new HttpPost(embeddingServerUrl + "/hybrid_search_qdrant");
            post.setHeader("Content-Type", ContentType.APPLICATION_JSON.toString());

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("query_vector", queryVector);
            requestBody.put("keyword", keyword); // 추가된 keyword 파라미터
            requestBody.put("limit", 8); // 유사도 top 8 결과 (keyword 포함)
            requestBody.put("vector_name", "petcaring_vector");
            requestBody.put("payload_field", "content"); // keyword를 검색할 payload 필드명 (필요에 따라 변경)

            post.setEntity(new StringEntity(objectMapper.writeValueAsString(requestBody), ContentType.APPLICATION_JSON));

            return client.execute(post, response -> {
                int statusCode = response.getCode();
                org.apache.hc.core5.http.HttpEntity entity = response.getEntity();

                if (statusCode == org.apache.hc.core5.http.HttpStatus.SC_OK && entity != null) {
                    JsonNode root = objectMapper.readTree(entity.getContent());
                    if (root.has("results")) {
                        List<Map<String, Object>> results = new ArrayList<>();
                        root.get("results").elements().forEachRemaining(node -> {
                            Map<String, Object> result = new HashMap<>();
                            if (node.has("payload")) {
                                Map<String, Object> payloadMap = objectMapper.convertValue(node.get("payload"), Map.class);
                                result.put("payload", payloadMap);
                            }
                            results.add(result);
                        });
                        return results;
                    }
                } else {
                    logger.error("Error during hybrid Qdrant search via Flask. Status: {}, Body: {}",
                            statusCode,
                            entity != null ? new String(entity.getContent().readAllBytes()) : null);
                }
                return new ArrayList<>();
            });
        } catch (IOException e) {
            logger.error("Error during hybrid Qdrant search request to Flask: {}", e.getMessage());
            throw e;
        }
    }

}