package com.example.petcaring.chat.service;

import com.example.petcaring.QA.service.QuestionService;
import com.example.petcaring.chat.domain.Pet;
import com.example.petcaring.chat.repository.PetRepository;
import com.example.petcaring.user.dto.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PetService {

    private final PetRepository petRepository;

    public List<Pet> getPetsByUserId(String userId) {
        return petRepository.findByUserId(userId);
    }
    // 특정 반려동물 ID와 사용자 ID로 정보 조회
    public Pet getPetByIdAndUserId(Long petId, String userId) {
        Optional<Pet> petOptional = petRepository.findByPetIdAndUserId(petId, userId);
        return petOptional.orElse(null);
    }
    public String buildPromptFromPets(String userId) {
        List<Pet> pets = getPetsByUserId(userId);
        if (pets.isEmpty()) {
            return "사용자가 키우는 반려동물 정보가 없습니다.";
        }

        StringBuilder petInfo = new StringBuilder();
        petInfo.append("아래는 사용자(").append(userId).append(")가 키우는 반려동물 정보입니다:\n");
        for (Pet pet : pets) {
            petInfo.append("- 이름: ").append(pet.getPetName())
                    .append("- 견종: ").append(pet.getBreed())
                    .append(", 나이: ").append(pet.getAge()).append("세")
                    .append(", 질병: ").append(pet.getDisease()== null ? "없음" : pet.getDisease()).append("\n");
        }
        petInfo.append("이 반려동물 정보를 참고하세요. 반려동물의 이름을 사용하여 설명해주세요.\n");
        return petInfo.toString();
    }

    public String buildPromptForSpecificPet(Long petId) {
        Pet pet = getPetById(petId);
        if (pet == null) {
            return "선택한 반려동물 정보가 없습니다.";
        }
        return String.format("선택한 반려동물 (%s) 정보입니다: 이름: %s, 견종: %s, 나이: %d살, 몸무게: %s, 질병: %s. 이 반려동물 정보를 참고하여 설명해주세요.",
                pet.getPetName(), pet.getPetName(), pet.getBreed(), pet.getAge(), pet.getWeight(), pet.getDisease() == null ? "없음" : pet.getDisease());
    }

    public Pet getPetById(Long id){
        Optional<Pet> petOptional = petRepository.findById(id);
        return petOptional.orElse(null);
    }
    @Transactional
    public Pet addPet(Pet pet) {
        // 현재 로그인한 사용자 ID 설정
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails) {
            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
            pet.setUserId(userDetails.getUsername());
            String userId = userDetails.getUsername();
            List<Pet> pets = getPetsByUserId(userId);
            if(!pets.isEmpty()){
                pet.setRepresent(false);
            }
        } else {
            throw new QuestionService.UnauthorizedException("로그인이 필요합니다.");
        }
        return petRepository.save(pet);
    }
    @Transactional
    public Pet updatePet(Long id, Pet updatedPet) {
        // 현재 인증된 사용자 가져오기
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        // 사용자가 인증되지 않았거나, 익명 사용자이면 로그인 예외 발생
        if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal().equals("anonymousUser")) {
            throw new QuestionService.UnauthorizedException("로그인이 필요합니다.");
        }

        // 사용자 정보 가져오기
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        String user_Id = userDetails.getUsername();
        Pet existingPet = petRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("정보가 없습니다."));

        if (!existingPet.getUserId().equals(user_Id)) {
            throw new AccessDeniedException("이 펫을 수정할 권한이 없습니다.");
        }

        // 대표 선택 변경 로직 추가
        if (updatedPet.isRepresent() && !existingPet.isRepresent()) {
            // 새로 대표로 선택되었고, 기존에는 대표가 아니었던 경우
            List<Pet> existingRepresentPets = petRepository.findByUserIdAndRepresentTrue(user_Id);
            for (Pet representPet : existingRepresentPets) {
                representPet.setRepresent(false);
                petRepository.save(representPet);
            }
        }

        // 필요한 필드만 업데이트
        existingPet.setPetName(updatedPet.getPetName());
        existingPet.setBreed(updatedPet.getBreed());
        existingPet.setAge(updatedPet.getAge());
        existingPet.setDisease(updatedPet.getDisease());
        existingPet.setWeight(updatedPet.getWeight());
        existingPet.setRepresent(updatedPet.isRepresent());
        return petRepository.save(existingPet);
    }
    @Transactional
    public void deletePet(Long id) {
        // 현재 인증된 사용자 가져오기
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        System.out.println("인증된 사용자: " + authentication.getName());
        System.out.println("권한들: " + authentication.getAuthorities());
        // 사용자가 인증되지 않았거나, 익명 사용자이면 로그인 예외 발생
        if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal().equals("anonymousUser")) {
            throw new QuestionService.UnauthorizedException("로그인이 필요합니다.");
        }

        // 사용자 정보 가져오기
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        String user_Id = userDetails.getUsername();
        Pet existingPet = petRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("정보가 없습니다."));

        if (!existingPet.getUserId().equals(user_Id)) {
            throw new AccessDeniedException("이 펫을 삭제할 권한이 없습니다.");
        }

        petRepository.delete(existingPet);
    }
}
