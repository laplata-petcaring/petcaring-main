package com.example.petcaring.user.service;

import com.example.petcaring.user.domain.User;
import com.example.petcaring.user.dto.LoginForm;
import com.example.petcaring.user.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class LoginService {
    private final UserRepository userRepository;

    public LoginService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

//    public LoginForm login(LoginForm loginForm){
//        //Optional<User> byUserId = userRepository.findByUserId(loginForm.getUserid());
//
//        if(userRepository.findByUserId(loginForm.getUserid())==true) {
//            User name = byUserId.get();
//
//            if (name.getUser_pw().equals(loginForm.getPassword())){
//                LoginForm dto = LoginForm.toUserDTO(name);
//                return dto;
//            }else {
//                return null;
//            }
//        }else{
//            return null;
//        }
//    }
}
