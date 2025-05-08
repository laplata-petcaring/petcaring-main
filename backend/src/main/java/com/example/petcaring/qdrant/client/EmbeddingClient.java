package com.example.petcaring.qdrant.client;

import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.http.ClassicHttpResponse;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;

public class EmbeddingClient {

    private final ObjectMapper objectMapper = new ObjectMapper();

    public List<Double> requestEmbedding(String text) throws Exception {
        try (CloseableHttpClient client = HttpClients.createDefault()) {
            HttpPost post = new HttpPost("http://localhost:5000/embed");
            //"http://43.202.9.123:8000/embed"
            String json = objectMapper.writeValueAsString(Map.of("text", text));
            post.setEntity(new StringEntity(json, ContentType.APPLICATION_JSON));

            try (ClassicHttpResponse response = client.execute(post)) {
                String responseBody = EntityUtils.toString(response.getEntity());
                Map<String, Object> map = objectMapper.readValue(responseBody, Map.class);
                return (List<Double>) map.get("embedding");
            }
        }
    }
}

