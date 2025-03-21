package com.example.petcaring.user.controller;

import com.example.petcaring.QA.dto.SuccessResponseDto;
import com.example.petcaring.user.service.MyPageService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class MyPageController {

    private final MyPageService myPageService;

    @PutMapping("/users/mypage")
    public SuccessResponseDto updateMypage(@RequestBody String name){
        myPageService.updateMypage(name);
        return new SuccessResponseDto(true);
    }
}
