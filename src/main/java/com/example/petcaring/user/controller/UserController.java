package com.example.petcaring.user.controller;

import com.example.petcaring.user.dto.SignupForm;

import com.example.petcaring.user.service.LoginService;
import com.example.petcaring.user.service.SignUpService;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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
    public String createForm() {
        return "users/sign_up";
    }

    @PostMapping("/users/sign_up")
    public String save(@Validated @ModelAttribute SignupForm user, BindingResult bindingResult, Model model) {
        List<String> errors = new ArrayList<>();

        // 전화번호 중복 체크
        if (signUpService.phoneCheck(user.getPhone())) {
            errors.add("이미 등록된 전화번호입니다.");
        }
        // 닉네임 중복 체크
        if (signUpService.nicknameCheck(user.getNickname())) {
            errors.add("이미 등록된 닉네임입니다.");
        }
        // 이메일 중복 체크
        if (signUpService.emailCheck(user.getEmail())) {
            errors.add("이미 등록된 이메일입니다.");
        }
        // 비밀번호와 비밀번호 확인이 일치하는지 검사
        if (!user.getPassword().equals(user.getConfirmPassword())) {
            errors.add("비밀번호와 비밀번호 확인이 일치하지 않습니다.");
        }
        if(!errors.isEmpty()){
            return "users/sign_up";
        }
        // 유효성 검사 오류가 있을 경우, 오류 메시지를 errors 리스트에 추가
        if (bindingResult.hasErrors()) {
            // 유효성 검사 오류 메시지 출력
            bindingResult.getFieldErrors().forEach(error -> {
                System.out.println("Validation error: " + error.getDefaultMessage());
            });
            errors.addAll(bindingResult.getFieldErrors().stream()
                    .map(error -> error.getDefaultMessage())
                    .collect(Collectors.toList()));
            model.addAttribute("errors", bindingResult.getAllErrors());  // 오류 메시지를 모델에 추가
            return "users/sign_up";  // 폼 페이지로 다시 돌아감
        }
        System.out.println("userController.save");
        System.out.println("userDTO = " + user.getUserid());
        signUpService.save(user);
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

    @PostMapping("/api/register")
    public @ResponseBody ResponseEntity<String> registerUser(@Validated @RequestBody SignupForm user, BindingResult bindingResult) {
        List<String> errors = new ArrayList<>();

        // 유효성 검사 오류가 있을 경우, 오류 메시지를 errors 리스트에 추가
        if (bindingResult.hasErrors()) {
            // 유효성 검사 오류 메시지 출력
            bindingResult.getFieldErrors().forEach(error -> {
                System.out.println("Validation error: " + error.getDefaultMessage());
            });

            errors.addAll(bindingResult.getFieldErrors().stream()
                    .map(error -> error.getDefaultMessage())
                    .collect(Collectors.toList()));
        }
        // 전화번호 중복 체크
        if (signUpService.phoneCheck(user.getPhone())) {
            errors.add("이미 등록된 전화번호입니다.");
        }
        // 닉네임 중복 체크
        if (signUpService.nicknameCheck(user.getNickname())) {
            errors.add("이미 등록된 닉네임입니다.");
        }
        // 이메일 중복 체크
        if (signUpService.emailCheck(user.getEmail())) {
            errors.add("이미 등록된 이메일입니다.");
        }

        // 비밀번호와 비밀번호 확인이 일치하는지 검사
        if (!user.getPassword().equals(user.getConfirmPassword())) {
            errors.add("비밀번호와 비밀번호 확인이 일치하지 않습니다.");
        }
        // 유효성 검사 실패 시 에러 메시지 반환
        if (!errors.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(String.join(", ", errors));
        }

        // 유효성 검사 성공 시 처리 로직
        return ResponseEntity.status(HttpStatus.OK).body("User registered successfully");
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
