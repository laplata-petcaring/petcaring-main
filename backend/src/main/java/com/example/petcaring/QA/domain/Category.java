package com.example.petcaring.QA.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "category")
@SequenceGenerator(name = "category_generator", sequenceName = "Category")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "categoryKey")
    private Integer categoryKey;

    @Column(name = "name")
    private String name;
}
