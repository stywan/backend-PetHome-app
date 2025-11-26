package com.pethome.backend.controller;

import com.pethome.backend.dto.PetRequest;
import com.pethome.backend.dto.PetResponse;
import com.pethome.backend.service.PetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pets")
@RequiredArgsConstructor
@Tag(name = "Pets", description = "API de gestión de mascotas")
@SecurityRequirement(name = "bearerAuth")
public class PetController {

    private final PetService petService;

    @GetMapping
    @Operation(summary = "Obtener todas las mascotas del usuario autenticado")
    public ResponseEntity<List<PetResponse>> getAllPets(Authentication authentication) {
        String userId = getUserIdFromAuth(authentication);
        List<PetResponse> pets = petService.getAllPetsByUserId(userId);
        return ResponseEntity.ok(pets);
    }

    @GetMapping("/{petId}")
    @Operation(summary = "Obtener una mascota por ID")
    public ResponseEntity<PetResponse> getPetById(
            @PathVariable String petId,
            Authentication authentication) {
        String userId = getUserIdFromAuth(authentication);
        PetResponse pet = petService.getPetById(petId, userId);
        return ResponseEntity.ok(pet);
    }

    @PostMapping
    @Operation(summary = "Crear una nueva mascota")
    public ResponseEntity<PetResponse> createPet(
            @Valid @RequestBody PetRequest request,
            Authentication authentication) {
        String userId = getUserIdFromAuth(authentication);
        PetResponse createdPet = petService.createPet(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdPet);
    }

    @PutMapping("/{petId}")
    @Operation(summary = "Actualizar una mascota existente")
    public ResponseEntity<PetResponse> updatePet(
            @PathVariable String petId,
            @Valid @RequestBody PetRequest request,
            Authentication authentication) {
        String userId = getUserIdFromAuth(authentication);
        PetResponse updatedPet = petService.updatePet(petId, request, userId);
        return ResponseEntity.ok(updatedPet);
    }

    @DeleteMapping("/{petId}")
    @Operation(summary = "Eliminar una mascota")
    public ResponseEntity<Void> deletePet(
            @PathVariable String petId,
            Authentication authentication) {
        String userId = getUserIdFromAuth(authentication);
        petService.deletePet(petId, userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/species/{species}")
    @Operation(summary = "Obtener mascotas por especie")
    public ResponseEntity<List<PetResponse>> getPetsBySpecies(
            @PathVariable String species,
            Authentication authentication) {
        String userId = getUserIdFromAuth(authentication);
        List<PetResponse> pets = petService.getPetsBySpecies(userId, species);
        return ResponseEntity.ok(pets);
    }

    private String getUserIdFromAuth(Authentication authentication) {
        // authentication.getName() retorna el email del JWT
        // Necesitamos buscar el usuario por email para obtener el ID
        String email = authentication.getName();

        // El servicio necesita buscar por email y retornar el userId
        // Por ahora, retornamos el email y dejamos que el servicio lo maneje
        return email;
    }
}
