package com.example.petcaring.chat.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "pet")
public class Pet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "pet_id")
    private Long petId;
    @Column(name = "user_id")
    private String userId;
    @Column(name = "breed")
    private String breed;
    @Column(name = "age")
    private int age;
    @Column(name = "disease")
    private String disease;
    @Column(name = "pet_name")
    private String petName;
    @Column(name = "weight")
    private String weight;
    @Column(name = "represent")
    private boolean represent;
}
