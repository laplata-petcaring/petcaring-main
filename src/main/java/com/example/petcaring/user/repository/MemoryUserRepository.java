package com.example.petcaring.user.repository;

import com.example.petcaring.user.domain.User;
import org.springframework.stereotype.Repository;

import java.util.*;


public class MemoryUserRepository implements UserRepository{

    private static Map<Integer, User> store = new HashMap<>();
    private static Integer sequence = 0;

    @Override
    public User save(User user) {
        user.setId(++sequence);
        store.put(user.getId(), user);
        return user;
    }

    @Override
    public Optional<User> findById(Integer id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public Optional<User> findByUserId(String user_id){
        return store.values().stream()
                .filter(user -> user.getUser_id().equals(user_id))
                .findAny();
    }

    @Override
    public Optional<User> findByName(String user_name) {
        return store.values().stream()
                .filter(user -> user.getUser_name().equals(user_name))
                .findAny();
    }

    @Override
    public List<User> findAll() {
        return new ArrayList<>(store.values());
    }

    public void clearStore(){
        store.clear();
    }
}
