package br.com.raroacademy.rarohardwares.domain.hardware.hardware.dto;

import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.HardwareStatus;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

public record HardwareRequestDTO(
        @NotBlank(message = "The name cannot be empty!")
        String serialNumber,

        @NotBlank
        String model,
        String brand,
        LocalDate dateAcquisition,
        String specifications,
        HardwareStatus status
) {
}
