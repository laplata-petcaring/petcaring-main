package com.example.petcaring.user.controller;

import com.example.petcaring.user.dto.LoginForm;
import com.example.petcaring.user.dto.SignupForm;
import com.example.petcaring.user.domain.User;
import com.example.petcaring.user.service.LoginService;
import com.example.petcaring.user.service.SignUpService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

@Controller
public class UserController {

    private final SignUpService signUpService;
    private final LoginService loginService;

    @Autowired
    public UserController(SignUpService signUpService, LoginService loginService){
        this.signUpService = signUpService;
        this.loginService = loginService;
    }

    @GetMapping("/users/new")
    public String createForm(){
        return "users/createUserForm";
    }

    @PostMapping("/users/new")
    public String create(SignupForm form){ // name 담아옴
        User user = new User();
        user.setUser_name(form.getName());
        signUpService.join(user);

        return "redirect:/"; //홈 화면으로 돌려보냄
    }

    @GetMapping("/users")
    public String list(Model model){
        List<User> users = signUpService.findUser();
        model.addAttribute("users", users);
        return "users/userList";
    }

    @GetMapping("/users/login")
    public String loginForm(){
        return "users/login";
    }

    @PostMapping("/users/login")
    public String login(LoginForm loginForm){
        User loginResult = new User();
        loginResult.setUser_id(loginForm.getUserid());
        loginResult.setUser_pw(loginForm.getPassword());

        if(loginResult != null){
            //session.setAttribute("loginEmail", loginResult.getEmail());
            return "users/pass";
        }else{
            return "users/login";
        }

    }
}
