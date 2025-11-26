package com.pethome.backend.dto;

import com.pethome.backend.entity.Pet;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PetResponse {

    private String id;
    private String name;
    private String species;
    private String breed;
    private Integer age;
    private Double weight;
    private String gender;
    private String color;
    private String imageUrl;
    private String userId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static PetResponse fromEntity(Pet pet) {
        return PetResponse.builder()
                .id(pet.getId())
                .name(pet.getName())
                .species(pet.getSpecies())
                .breed(pet.getBreed())
                .age(pet.getAge())
                .weight(pet.getWeight())
                .gender(pet.getGender())
                .color(pet.getColor())
                .imageUrl(pet.getImageUrl())
                .userId(pet.getUser().getId())
                .createdAt(pet.getCreatedAt())
                .updatedAt(pet.getUpdatedAt())
                .build();
    }
}
