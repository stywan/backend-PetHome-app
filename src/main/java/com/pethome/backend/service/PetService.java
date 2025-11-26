package com.pethome.backend.service;

import com.pethome.backend.dto.PetRequest;
import com.pethome.backend.dto.PetResponse;
import com.pethome.backend.entity.Pet;
import com.pethome.backend.entity.User;
import com.pethome.backend.repository.PetRepository;
import com.pethome.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PetService {

    private final PetRepository petRepository;
    private final UserRepository userRepository;

    /**
     * Helper method para obtener User por email o ID
     */
    private User getUserByEmailOrId(String emailOrId) {
        // Primero intentamos buscar por email
        return userRepository.findByEmail(emailOrId)
                .or(() -> userRepository.findById(emailOrId))
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    }

    @Transactional(readOnly = true)
    public List<PetResponse> getAllPetsByUserId(String emailOrId) {
        log.debug("Fetching all pets for user: {}", emailOrId);
        User user = getUserByEmailOrId(emailOrId);
        return petRepository.findByUserId(user.getId()).stream()
                .map(PetResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PetResponse getPetById(String petId, String emailOrId) {
        log.debug("Fetching pet with id: {} for user: {}", petId, emailOrId);
        User user = getUserByEmailOrId(emailOrId);
        Pet pet = petRepository.findByIdAndUserId(petId, user.getId())
                .orElseThrow(() -> new RuntimeException("Mascota no encontrada o no pertenece al usuario"));
        return PetResponse.fromEntity(pet);
    }

    @Transactional
    public PetResponse createPet(PetRequest request, String emailOrId) {
        log.debug("Creating new pet for user: {}", emailOrId);

        User user = getUserByEmailOrId(emailOrId);

        Pet pet = Pet.builder()
                .name(request.getName())
                .species(request.getSpecies())
                .breed(request.getBreed())
                .age(request.getAge())
                .weight(request.getWeight())
                .gender(request.getGender())
                .color(request.getColor())
                .imageUrl(request.getImageUrl())
                .user(user)
                .build();

        Pet savedPet = petRepository.save(pet);
        log.info("Pet created successfully with id: {}", savedPet.getId());

        return PetResponse.fromEntity(savedPet);
    }

    @Transactional
    public PetResponse updatePet(String petId, PetRequest request, String emailOrId) {
        log.debug("Updating pet with id: {} for user: {}", petId, emailOrId);

        User user = getUserByEmailOrId(emailOrId);
        Pet pet = petRepository.findByIdAndUserId(petId, user.getId())
                .orElseThrow(() -> new RuntimeException("Mascota no encontrada o no pertenece al usuario"));

        pet.setName(request.getName());
        pet.setSpecies(request.getSpecies());
        pet.setBreed(request.getBreed());
        pet.setAge(request.getAge());
        pet.setWeight(request.getWeight());
        pet.setGender(request.getGender());
        pet.setColor(request.getColor());
        pet.setImageUrl(request.getImageUrl());

        Pet updatedPet = petRepository.save(pet);
        log.info("Pet updated successfully with id: {}", updatedPet.getId());

        return PetResponse.fromEntity(updatedPet);
    }

    @Transactional
    public void deletePet(String petId, String emailOrId) {
        log.debug("Deleting pet with id: {} for user: {}", petId, emailOrId);

        User user = getUserByEmailOrId(emailOrId);
        Pet pet = petRepository.findByIdAndUserId(petId, user.getId())
                .orElseThrow(() -> new RuntimeException("Mascota no encontrada o no pertenece al usuario"));

        petRepository.delete(pet);
        log.info("Pet deleted successfully with id: {}", petId);
    }

    @Transactional(readOnly = true)
    public List<PetResponse> getPetsBySpecies(String emailOrId, String species) {
        log.debug("Fetching pets by species: {} for user: {}", species, emailOrId);
        User user = getUserByEmailOrId(emailOrId);
        return petRepository.findByUserIdAndSpecies(user.getId(), species).stream()
                .map(PetResponse::fromEntity)
                .collect(Collectors.toList());
    }
}
