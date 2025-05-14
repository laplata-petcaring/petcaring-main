package com.example.petcaring.chat.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Setter
@Getter
@Table(name = "supplement")
public class Supplement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @Column(name = "supplement_name")
    private String name;
    @Column(name = "url")
    private String url;
    @Column(name = "content")
    private String content;
    @Column(name = "pet_type")
    private String pet_type;
    @Column(name = "disease")
    private String disease;
}
