package com.example.petcaring.Place.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import jakarta.persistence.*;

@Entity
@Setter
@Getter
@Table(name = "local")
public class Local {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @Column(name = "localName")
    private String localName;
    @Column(name = "placeName")
    private String placeName;
    @Column(name = "address")
    private String address;
    @Column(name = "url")
    private String url;

}

