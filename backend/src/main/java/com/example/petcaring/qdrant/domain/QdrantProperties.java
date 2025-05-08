package com.example.petcaring.qdrant.domain;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@ConfigurationProperties(prefix = "qdrant")
@Component
@Getter
@Setter
public class QdrantProperties {
    private String endpoint;
    private String apiKey;
    private String collection;
}
