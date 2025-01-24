package com.example.petcaring;

import com.example.petcaring.user.repository.MemoryUserRepository;
import com.example.petcaring.user.repository.UserRepository;
import com.example.petcaring.user.service.SignUpService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SpringConfig {

    @Bean
    public SignUpService userService(){
        return new SignUpService(userRepository());
    }

    @Bean
    public UserRepository userRepository(){
        return new MemoryUserRepository();
    }
}
