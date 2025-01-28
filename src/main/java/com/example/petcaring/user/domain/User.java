package com.example.petcaring.user.domain;

import com.example.petcaring.user.dto.SignupForm;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Setter
@Getter
@SequenceGenerator(name = "user_generator", sequenceName = "user")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Integer id;

    @Column(name = "user_id")
    private  String userId;
    @Column(name = "user_name")
    private  String user_name;
    @Column(name = "user_email")
    private  String user_email;
    @Column(name = "user_pw")
    private  String user_pw;
    @Column(name = "user_tel")
    private  String user_tel;
    @Column(name = "nickname")
    private  String nickname;

    @CreationTimestamp
    @Column(name = "created_date")
    private LocalDateTime created_date;
    @Column(name = "profile_url")
    private  String profile_url;

    public static User toUserEntity(SignupForm userDTO) {
        User userEntity = new User();
        userEntity.setUserId(userDTO.getUserid());
        userEntity.setUser_email(userDTO.getEmail());
        userEntity.setUser_pw(userDTO.getPassword());
        userEntity.setUser_tel(userDTO.getPhone());
        userEntity.setNickname(userDTO.getUserid());
        userEntity.setUser_name(userDTO.getName());
        return userEntity;
    }

    public static User toUpdateUserEntity(SignupForm userDTO) {
        User userEntity = new User();
        userEntity.setUserId(userDTO.getUserid());
        userEntity.setUser_email(userDTO.getEmail());
        userEntity.setUser_pw(userDTO.getPassword());
        userEntity.setUser_tel(userDTO.getPhone());
        userEntity.setNickname(userDTO.getUserid());
        userEntity.setUser_name(userDTO.getName());
        return userEntity;
    }
}
