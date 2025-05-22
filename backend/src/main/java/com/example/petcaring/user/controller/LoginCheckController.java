package com.example.petcaring.user.controller;

import com.example.petcaring.QA.dto.SuccessResponseDto;
import com.example.petcaring.user.dto.CustomUserDetails;
import com.example.petcaring.user.dto.SignupForm;
import com.example.petcaring.user.service.SignUpService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
public class LoginCheckController {

    @GetMapping("/api/auth/check")
    public ResponseEntity<Map<String, Boolean>> checkLoginStatus() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        boolean isAuthenticated = authentication != null && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);

        Map<String, Boolean> response = new HashMap<>();
        response.put("authenticated", isAuthenticated);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/api/auth/status")
    public ResponseEntity<Map<String, Object>> checkLoginAndRole() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        boolean isAuthenticated = authentication != null &&
                authentication.isAuthenticated() &&
                !(authentication instanceof AnonymousAuthenticationToken);

        Map<String, Object> response = new HashMap<>();
        response.put("authenticated", isAuthenticated);

        if (isAuthenticated) {
            // 권한 목록 가져오기
            Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();

            // ROLE_ 접두어 제거해서 보냄
            List<String> roles = authorities.stream()
                    .map(GrantedAuthority::getAuthority)
                    .map(role -> role.replace("ROLE_", ""))
                    .toList();

            response.put("roles", roles);

            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
            String userId = userDetails.getUsername();
            response.put("username", userId);
        }

        return ResponseEntity.ok(response);
    }}

