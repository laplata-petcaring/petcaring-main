package com.example.petcaring.chat.controller;

import com.example.petcaring.chat.domain.Pet;
import com.example.petcaring.chat.service.PetService;
import com.example.petcaring.user.dto.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class PetController {

    private final PetService petService;

    @GetMapping("/api/pet")
    public ResponseEntity<List<Pet>> getPets(@AuthenticationPrincipal CustomUserDetails userDetails) {
        String userId = userDetails.getUsername();
        List<Pet> pets = petService.getPetsByUserId(userId);
        return ResponseEntity.ok(pets);
    }

    @GetMapping("/api/pet/{id}")
    public ResponseEntity<Pet> getPet(@PathVariable Long id) {
        Pet pet = petService.getPetById(id);
        return ResponseEntity.ok(pet);
    }

    @PostMapping("/api/pet")
    public ResponseEntity<Pet> addPet(@RequestBody Pet pet, @AuthenticationPrincipal CustomUserDetails userDetails) {
        pet.setUserId(userDetails.getUsername());
        Pet savedPet = petService.addPet(pet);
        return ResponseEntity.ok(savedPet);
    }
    @PutMapping("/api/pet/{id}")
    public ResponseEntity<Pet> updatePet(@PathVariable Long id, @RequestBody Pet pet) {
        Pet updated = petService.updatePet(id, pet);
        return ResponseEntity.ok(updated);
    }
    @DeleteMapping("/api/pet/{id}")
    public ResponseEntity<Map<String, String>> deletePet(@PathVariable Long id) {
        petService.deletePet(id);
        Map<String, String> result = new HashMap<>();
        result.put("response", "success");
        return ResponseEntity.ok(result);
    }
}

