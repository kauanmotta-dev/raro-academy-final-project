package br.com.raroacademy.rarohardwares.domain.hardwaremovement.dto;

import br.com.raroacademy.rarohardwares.domain.hardwaremovement.entity.TypeMovement;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record HardwareMovementRequestDTO(

        @NotNull
         String employeeCPF,
        @NotBlank
         String hardwareSerialNumber,
        @NotNull
         TypeMovement type,
         String observation
) {}
