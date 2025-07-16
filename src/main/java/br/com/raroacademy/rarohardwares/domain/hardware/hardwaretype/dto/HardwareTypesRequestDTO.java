package br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.dto;


import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record HardwareTypesRequestDTO(

        @NotBlank(message = "A hardware type must have a name.")
        String name,
        @Min(value = 0, message = "A minimum amount in stock must be assigned to a hardware type.")
        Integer minimumStock
) {}

