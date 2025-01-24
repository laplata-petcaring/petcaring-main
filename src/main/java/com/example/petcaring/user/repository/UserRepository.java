package com.example.petcaring.user.repository;

import com.example.petcaring.user.domain.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository {
    User save(User user);
    Optional<User> findById(Integer id);
    Optional<User> findByUserId(String user_id);
    Optional<User> findByName(String user_name);
    List<User> findAll();
}
