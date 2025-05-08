package com.example.petcaring.chat.controller;

import com.example.petcaring.chat.service.SupplementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
public class SupplementController {

    @Autowired
    private SupplementService supplementService;

    @GetMapping("/prompt/{petId}")
    public String getPrompt(@PathVariable Long petId) {
        return supplementService.generatePromptByPetId(petId);
    }
}
