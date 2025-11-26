package com.pethome.backend.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PetRequest {

    @NotBlank(message = "El nombre es requerido")
    @Size(min = 2, max = 50, message = "El nombre debe tener entre 2 y 50 caracteres")
    private String name;

    @NotBlank(message = "La especie es requerida")
    private String species;

    @NotBlank(message = "La raza es requerida")
    private String breed;

    @NotNull(message = "La edad es requerida")
    @Min(value = 0, message = "La edad no puede ser negativa")
    @Max(value = 50, message = "La edad debe ser menor a 50 años")
    private Integer age;

    @NotNull(message = "El peso es requerido")
    @DecimalMin(value = "0.1", message = "El peso debe ser mayor a 0")
    @DecimalMax(value = "500.0", message = "El peso debe ser menor a 500kg")
    private Double weight;

    @NotBlank(message = "El género es requerido")
    @Pattern(regexp = "Male|Female", message = "El género debe ser Male o Female")
    private String gender;

    @NotBlank(message = "El color es requerido")
    private String color;

    private String imageUrl;
}
