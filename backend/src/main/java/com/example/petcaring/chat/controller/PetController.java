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
    public ResponseEntity<Pet> getPet(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails userDetails) {
        Pet pet = petService.getPetByIdAndUserId(id, userDetails.getUsername());
        return ResponseEntity.ok(pet);
    }


    @PostMapping("/api/pet")
    public ResponseEntity<Pet> addPet(@RequestBody Pet pet, @AuthenticationPrincipal CustomUserDetails userDetails) {
        pet.setUserId(userDetails.getUsername());
        Pet savedPet = petService.addPet(pet);
        return ResponseEntity.ok(savedPet);
    }
    @PutMapping("/api/pet/{id}")
    public ResponseEntity<Pet> updatePet(@PathVariable Long id, @RequestBody Pet pet, @AuthenticationPrincipal CustomUserDetails userDetails) {
        try {
            Pet updated = petService.updatePet(id, pet);
            return ResponseEntity.ok(updated);
        } catch (org.springframework.security.access.AccessDeniedException e) {
            return ResponseEntity.status(403).build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    @DeleteMapping("/api/pet/{id}")
    public ResponseEntity<Map<String, String>> deletePet(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails userDetails) {
        try {
            petService.deletePet(id);
            Map<String, String> result = new HashMap<>();
            result.put("response", "success");
            return ResponseEntity.ok(result);
        } catch (org.springframework.security.access.AccessDeniedException e) {
            return ResponseEntity.status(403).build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}

