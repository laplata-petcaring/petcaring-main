package com.example.petcaring.user.service;

import com.example.petcaring.user.domain.User;
import com.example.petcaring.user.dto.CustomUserDetails;
import com.example.petcaring.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final PasswordEncoder passwordEncoder;
    private UserRepository userRepository;
    @Autowired
    public CustomUserDetailsService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        System.out.println("찾는 username: " + username);

        User user = userRepository.findByuserId(username).orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        System.out.println("조회된 name: " + user.getUserPw());

        if (user == null) {
            throw new UsernameNotFoundException("User not found: " + username);
        }
        boolean isAdmin = checkIfUserIsAdmin(user);

        // CustomUserDetails 객체를 생성하여 반환
        return new CustomUserDetails(user, isAdmin);

    }

    private boolean checkIfUserIsAdmin(User user) {
        //사용자가 "admin"일 경우 관리자 권한 부여
        return user.getUserId().equals("admin");
    }
}

