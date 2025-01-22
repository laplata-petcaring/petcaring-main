package com.example.petcaring;

import com.example.petcaring.user.repository.MemoryUserRepository;
import com.example.petcaring.user.repository.UserRepository;
import com.example.petcaring.user.service.UserService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SpringConfig {

    @Bean
    public UserService userService(){
        return new UserService(userRepository());
    }

    @Bean
    public UserRepository userRepository(){
        return new MemoryUserRepository();
    }
}
