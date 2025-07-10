package br.com.raroacademy.rarohardwares.domain.hardware.hardwaremovement.dto;

import br.com.raroacademy.rarohardwares.domain.hardware.hardwaremovement.entity.TypeMovement;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record HardwareMovementRequestDTO(

        @NotNull
         String employeeCPF,
        @NotBlank
        List<String> hardwareSerialNumber,
        @NotNull
         TypeMovement type,
         String observation
) {}
