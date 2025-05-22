package com.example.petcaring.nutrient.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Table(name = "nutrient")
@SequenceGenerator(name = "nutrient_generator", sequenceName = "nutrient")
public class Nutrient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "name")
    private String name;
    @Column(name = "content")
    private String content;
    @Column(name = "kcal")
    private Integer kcal;
    @Column(name = "water")
    private Float water;
    @Column(name = "protein")
    private Float protein;
    @Column(name = "fat")
    private Float fat;
    @Column(name = "carbohydrate")
    private Float carbohydrate;
    @Column(name = "sugar")
    private Float sugar;
    @Column(name = "dietary_fiber")
    private Float dietary_fiber;
    @Column(name = "calcium")
    private Integer calcium;
    @Column(name = "sodium")
    private Integer sodium;
    @Column(name = "vitamin")
    private Integer vitamin;
    @Column(name = "potassium")
    private Float potassium;
}
