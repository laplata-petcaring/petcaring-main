package com.example.petcaring.user.domain;

import com.example.petcaring.user.dto.SignupForm;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Setter
@Getter
@Table(name = "user")
@SequenceGenerator(name = "user_generator", sequenceName = "User")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "user_id")
    private  String userId;
    @Column(name = "user_name")
    private  String userName;
    @Column(name = "user_email")
    private  String userEmail;
    @Column(name = "user_pw")
    private  String userPw;
    @Column(name = "user_tel")
    private  String userTel;
    @Column(name = "nickname")
    private  String nickName;

    @CreationTimestamp
    @Column(name = "created_date")
    private LocalDateTime created_date;

    @Column(name = "profile_url")
    private  String profile_url;


    public static User toUserEntity(SignupForm userDTO) {
        User userEntity = new User();
        userEntity.setUserId(userDTO.getUserid());
        userEntity.setUserEmail(userDTO.getEmail());
        userEntity.setUserPw(userDTO.getPassword());
        userEntity.setUserTel(userDTO.getPhone());
        userEntity.setUserId(userDTO.getUserid());
        userEntity.setUserName(userDTO.getName());
        userEntity.setNickName(userDTO.getNickname());
        return userEntity;
    }

    public static User toUpdateUserEntity(SignupForm userDTO) {
        User userEntity = new User();
        userEntity.setUserId(userDTO.getUserid());
        userEntity.setUserEmail(userDTO.getEmail());
        userEntity.setUserPw(userDTO.getPassword());
        userEntity.setUserTel(userDTO.getPhone());
        userEntity.setUserId(userDTO.getUserid());
        userEntity.setUserName(userDTO.getName());
        userEntity.setNickName(userDTO.getNickname());
        return userEntity;
    }
}
