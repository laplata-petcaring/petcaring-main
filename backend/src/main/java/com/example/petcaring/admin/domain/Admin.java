package com.example.petcaring.admin.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@SequenceGenerator(name = "admin_generator", sequenceName = "admin")
public class Admin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "adminKey")
    private Integer adminKey;

    @Column(name = "adminId")
    private String adminId;

    @Column(name = "adminPw")
    private String adminPw;

    @Column(name = "name")
    private String name;

    @Column(name = "admin")
    private Integer admin;
}
