package com.example.petcaring;

import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TempDirConfig {
    @PostConstruct
    public void setTempDir() {
        System.setProperty("java.io.tmpdir", "C:/Temp");
    }
}
