package com.example.petcaring.user.controller;

import com.example.petcaring.QA.dto.SuccessResponseDto;
import com.example.petcaring.user.dto.UserProfileResponse;
import com.example.petcaring.user.service.MyPageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class MyPageController {

    private final MyPageService myPageService;

    @GetMapping("/api/mypage")
    public ResponseEntity<UserProfileResponse> getUserInfo() {
        UserProfileResponse userProfile = myPageService.getUserProfile();
        if (userProfile != null) {
            return ResponseEntity.ok(userProfile);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
