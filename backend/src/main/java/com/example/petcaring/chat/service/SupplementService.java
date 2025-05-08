package com.example.petcaring.chat.service;

import com.example.petcaring.chat.domain.Pet;
import com.example.petcaring.chat.domain.Supplement;
import com.example.petcaring.chat.repository.SupplementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.stream.Collectors;
import java.util.ArrayList;
import java.util.List;

@Service
public class SupplementService {
    @Autowired
    private SupplementRepository supplementRepository;
    @Autowired
    private PetService petService; // gemini.service에 있는 PetService라고 가정
    @Autowired
    private KeywordExtractService keywordExtractService;

    public String getPetTypeFromBreed(String breed) {
        if (breed.contains("고양이") || breed.contains("페르시안")) {
            return "고양이";
        } else {
            return "강아지";
        }
    }

    public boolean isSeniorPet(String petType, int age, String weight) {
        if (petType.equals("강아지")) {
            try {
                double weightKg = Double.parseDouble(weight.replaceAll("[^0-9.]", ""));
                if (weightKg <= 10) {
                    return age >= 8;
                } else if (weightKg <= 25) {
                    return age >= 7;
                } else if (weightKg <= 45) {
                    return age >= 6;
                } else {
                    return age >= 5;
                }
            } catch (NumberFormatException e) {
                System.err.println("몸무게 파싱 오류: " + weight + ". 소형견 기준으로 노령 판단.");
                return age >= 8; // 파싱 오류 시 소형견 기준으로 판단
            }
        } else if (petType.equals("고양이")) {
            return age >= 11;
        }
        return false; // 기타 경우 (발생 가능성 낮음)
    }

    public String generatePromptByPetId(Long petId) {
        Pet pet = petService.getPetById(petId);

        if (pet == null) {
            return "해당하는 반려동물 정보가 없습니다.";
        }

        String petBreed = pet.getBreed();
        int petAge = pet.getAge();
        String petWeight = pet.getWeight();
        String petDisease = pet.getDisease() != null ? pet.getDisease().trim() : "";
        String petName = pet.getPetName();
        String targetPetType = getPetTypeFromBreed(petBreed);
        boolean isSenior = isSeniorPet(targetPetType, petAge, petWeight);

        List<String> searchDiseases = new ArrayList<>();
        if (!petDisease.isEmpty()) {
            String extractedKeyword = keywordExtractService.extractDisease(petDisease);
            System.out.println("추출 키워드: " + extractedKeyword);
            if (extractedKeyword != null && !extractedKeyword.equals("없음")) {
                searchDiseases.add(extractedKeyword.trim().replaceAll("[^가-힣a-zA-Z0-9]", ""));
            }
            String[] diseases = petDisease.split("\\s*,\\s*");
            System.out.println("분리된 질병명: " + Arrays.toString(diseases));
            searchDiseases.addAll(Arrays.asList(diseases));
            System.out.println("searchDiseases 내용: " + searchDiseases);
        }
        if (isSenior) {
            searchDiseases.add("노령");
        }

        List<Supplement> filteredSupplements = new ArrayList<>();
        if (!searchDiseases.isEmpty()) {
            for (String keyword : searchDiseases) {
                System.out.println("keyword 있음: " + keyword + ", targetPetType: " + targetPetType);
                List<Supplement> supplements = supplementRepository.findByPetTypeAndDiseaseOrContent(targetPetType, keyword);
                System.out.println("findByPetTypeAndDiseaseOrContent 결과 크기: " + supplements.size());
                for (Supplement supplement : supplements) {
                    if (!filteredSupplements.contains(supplement)) {
                        filteredSupplements.add(supplement);
                    }
                }
            }
            // 질병이 있는 경우, 질병이 '없음'인 영양제도 함께 추가
            List<Supplement> noDiseaseSupplements = supplementRepository.findByPetTypeAndNoDisease(targetPetType);
            for (Supplement supplement : noDiseaseSupplements) {
                if (!filteredSupplements.contains(supplement)) {
                    filteredSupplements.add(supplement);
                }
            }
            System.out.println("filteredSupplements: " + filteredSupplements);
        } else {
            System.out.println("keyword 없음");
            filteredSupplements = supplementRepository.findByPet_typeContaining(targetPetType);
        }

        StringBuilder promptBuilder = new StringBuilder();

        promptBuilder.append("다음은 ").append(petBreed).append(" ");
        if (petName != null && !petName.isEmpty()) {
            promptBuilder.append(petName).append("의 ");
        }
        promptBuilder.append("정보입니다.\n");
        promptBuilder.append("나이: ").append(petAge).append("세\n");
        promptBuilder.append("몸무게: ").append(petWeight).append("\n");
        promptBuilder.append("현재 질병: ").append(petDisease).append("\n\n");

        promptBuilder.append("다음은 ").append(targetPetType).append("에 관련된 영양제 정보입니다.\n");

        if (!filteredSupplements.isEmpty()) {
            promptBuilder.append("추천 영양제:\n");
            for (Supplement supplement : filteredSupplements) {
                promptBuilder.append("- 이름: ").append(supplement.getName()).append("\n");
                promptBuilder.append("  URL: ").append(supplement.getUrl()).append("\n");
                promptBuilder.append("  설명: ").append(supplement.getContent()).append("\n");
                promptBuilder.append("  관련 질병: ").append(supplement.getDisease()).append("\n");
                promptBuilder.append("\n");
            }
        } else {
            promptBuilder.append("해당 조건에 맞는 영양제 정보가 없습니다.\n");
        }

        return promptBuilder.toString();

    }
}
