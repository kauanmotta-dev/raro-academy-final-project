package br.com.raroacademy.rarohardwares.domain.hardware.requiredhardware.dto;

import jakarta.validation.constraints.Min;

public record RequiredHardwareRequestDTO(
        @Min(value = 0, message = "The id_employee must be above 0")
        Long idEmployee,

        @Min(value = 0, message = "The id_type must be above 0")
        Long idType,

        @Min(value = 1, message = "The quantityNeeded must be above or equal 1")
        Integer quantityNeeded
) {
}
