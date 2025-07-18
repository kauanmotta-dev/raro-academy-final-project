package br.com.raroacademy.rarohardwares.domain.hardware.hardware.dto;

import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.HardwareStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

import java.time.LocalDate;
import java.util.Map;

public record HardwareRequestDTO(
        @NotBlank(message = "The name cannot be empty!")
        String serialNumber,

        @NotBlank(message = "The model cannot be empty!")
        String model,

        @NotBlank(message = "The brand cannot be empty!")
        String brand,

        @PastOrPresent(message = "The acquisition date cannot be in the future!")
        LocalDate dateAcquisition,

        @NotNull(message = "The status must be provided")
        HardwareStatus status,

        Map<String, String> specifications
        ) {
}
