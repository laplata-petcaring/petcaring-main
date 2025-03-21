package com.example.petcaring.user.config;

import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class DecodeConfig {
    @Bean
    public BCryptPasswordEncoder encodePwd () {
        //단방향 암호화
        return new BCryptPasswordEncoder();
    }
}
