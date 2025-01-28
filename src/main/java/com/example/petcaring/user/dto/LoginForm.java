package com.example.petcaring.user.dto;

import com.example.petcaring.user.domain.User;

public class LoginForm {

    private String userid;
    private String password;

    public String getUserid() {
        return userid;
    }
    public void setUserid(String userid) {
        this.userid = userid;
    }
    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public static LoginForm toUserDTO(User user){
        LoginForm userDTO = new LoginForm();
        userDTO.setUserid(user.getUserId());
        userDTO.setPassword(user.getUser_pw());

        return userDTO;
    }

    @Override
    public String toString() {
        return "LoginForm{" +
                "userid='" + userid + '\'' +
                ", password='" + password + '\'' +
                '}';
    }
}
