package br.com.raroacademy.rarohardwares.domain.hardwaremovement.dto;

import br.com.raroacademy.rarohardwares.domain.hardwaremovement.entity.TypeMovement;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RequestHardwareMovementDTO(

        @NotNull
         int employeeCPF,
        @NotBlank
         String hardwareSerialNumber,
        @NotNull
        TypeMovement type,
         String observation
) {}
