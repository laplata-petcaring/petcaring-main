package com.example.petcaring.user.service;

import com.example.petcaring.QA.service.QuestionService;
import com.example.petcaring.user.domain.User;
import com.example.petcaring.user.dto.CustomUserDetails;
import com.example.petcaring.user.dto.UserProfileResponse;
import com.example.petcaring.user.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.ResponseStatus;
@Service
@AllArgsConstructor
public class MyPageService {

    @Autowired
    private final UserRepository userRepository;

    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserDetails) {
            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
            return userRepository.findByuserId(userDetails.getUsername())
                    .orElseThrow(() -> new RuntimeException("로그인한 사용자를 찾을 수 없습니다."));
        }
        return null; // 또는 예외 처리
    }

    public UserProfileResponse getUserProfile() {
        User currentUser = getCurrentUser();
        if (currentUser != null) {
            return new UserProfileResponse(
                    currentUser.getUserName(),
                    currentUser.getNickName(),
                    currentUser.getUserEmail(),
                    currentUser.getUserId(),
                    currentUser.getUserTel()
            );
        }
        return null;
    }
}
