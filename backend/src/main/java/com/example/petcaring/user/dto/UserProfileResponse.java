package com.example.petcaring.user.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UserProfileResponse {
    private String name;
    private String nickname;
    private String email;
    private String username; // 아이디
    private String phoneNumber;
}
