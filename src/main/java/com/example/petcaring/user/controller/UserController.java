package com.example.petcaring.user.controller;

import com.example.petcaring.user.dto.SignupForm;

import com.example.petcaring.user.service.LoginService;
import com.example.petcaring.user.service.SignUpService;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Controller
@RequiredArgsConstructor
public class UserController {

    private final SignUpService signUpService;
    private final LoginService loginService;

    @GetMapping("/main")
    public String mainPage() {
        return "main";
    }

    @GetMapping("/users/sign_up")
    public String createForm(){
        return "users/sign_up";
    }

    @PostMapping("/users/sign_up")
    public String save(@Validated @ModelAttribute SignupForm userDTO, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            bindingResult.getAllErrors().forEach(error -> {
                System.out.println("Validation error: " + error.getDefaultMessage());
            });
        }
        System.out.println("userController.save");
        System.out.println("userDTO = " + userDTO.getUserid());
        signUpService.save(userDTO);
        return "redirect:/main";
    }

    @PostMapping("/api/check-username")
    public @ResponseBody boolean idCheck(@RequestBody Map<String, String> user) {
        String userid = user.get("userid"); // JSON 요청에서 "userid" 값 추출
        System.out.println("userId = " + userid);

        if (userid == null || userid.isEmpty()) {
            throw new IllegalArgumentException("userid is missing or empty");
        }

        String checkResult = signUpService.idCheck(userid);
        System.out.println(checkResult);
        return checkResult != null;
    }

    @GetMapping("/users/login")
    public String loginForm(){
        return "users/login";
    }

    @PostMapping("/users/login")
    public String login(@ModelAttribute SignupForm memberDTO, HttpSession session) {
        SignupForm loginResult = signUpService.login(memberDTO);
        if (loginResult != null) {
            // login 성공
            session.setAttribute("loginId", loginResult.getUserid());
            return "main";
        } else {
            // login 실패
            return "users/login";
        }
    }
}
