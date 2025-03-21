package com.example.petcaring.user.service;

import com.example.petcaring.user.dto.CustomUserDetails;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.ResponseStatus;
@Service
public class MyPageService {

    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public static class UnauthrizedException extends RuntimeException{
        public UnauthrizedException(String message){super(message);}
    }

    @Transactional
    public void updateMypage(String name){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(authentication == null || authentication.isAuthenticated() ||authentication.getPrincipal().equals("anonymousUser")){
            throw new UnauthrizedException("로그인이 필요합니다.");
        }

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        String username = userDetails.getName();

    }
}
