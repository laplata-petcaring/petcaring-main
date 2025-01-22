package com.example.petcaring.user.service;

import com.example.petcaring.user.domain.User;
import com.example.petcaring.user.repository.MemoryUserRepository;
import com.example.petcaring.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;


public class UserService {

    private final UserRepository userRepository;


    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /** 회원 가입 **/
    public Integer join(User user){

        extracted(user);  /** 같은 이름이 있는 중복 회원X **/

        userRepository.save(user);
        return user.getId();
    }

    private void extracted(User user) {
        userRepository.findByName(user.getUser_name())
            .ifPresent(e->{
                throw new IllegalStateException("이미 존재하는 회원입니다.");
            });
    }

    /** 전체 회원 조회 **/
    public List<User> findUser(){
        return userRepository.findAll();
    }

    public Optional<User> findOne(Integer userId){
        return userRepository.findById(userId);
    }
}
