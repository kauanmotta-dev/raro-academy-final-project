package br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.dto;


import jakarta.validation.constraints.Min;
import lombok.Data;

public record HardwareTypesUpdateRequestDTO(

        String name,
        @Min(value = 0, message = "A minimum amount in stock must be assigned to a hardware type.")
        Integer minimumStock
) {}

