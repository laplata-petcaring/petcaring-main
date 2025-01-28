package com.example.petcaring.user.dto;

import com.example.petcaring.user.domain.User;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class SignupForm {

    private String userid;
    private String name;
    private String password;
    private String email;
    private String phone;
    private String nickname;

    public static SignupForm toUserDTO(User userEntity) {
        SignupForm userDTO = new SignupForm();
        userDTO.setName(userEntity.getUser_name());
        userDTO.setPassword(userEntity.getUser_pw());
        userDTO.setEmail(userEntity.getUser_email());
        userDTO.setPhone(userEntity.getUser_tel());
        userDTO.setNickname(userEntity.getNickname());
        return userDTO;
    }

}
