package com.example.petcaring.Place.dto;

import com.example.petcaring.Place.domain.Local;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class LocalResponseDto {
    private String name;
    private String category;
    private String address;
    private String url;
    private String localName;
    private Integer number;

    public LocalResponseDto(Local local){
        this.name= local.getName();
        this.category=local.getCategory();
        this.address=local.getAddress();
        this.url=local.getUrl();
        this.localName=local.getLocalName();
        this.number=local.getNumber();
    }
}
