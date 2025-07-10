package br.com.raroacademy.rarohardwares.domain.hardware.hardwaremovement.dto;

import br.com.raroacademy.rarohardwares.domain.hardware.hardwaremovement.entity.TypeMovement;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record HardwareMovementRequestDTO(

        @NotBlank(message = "The Employee CPF cannot be empty!")
         String employeeCPF,
        @NotEmpty(message = "The Hardware Serial Number cannot be empty!")
        List<String> hardwareSerialNumber,
        @NotNull(message = "The Typo Movement is Mandatory")
         TypeMovement type,
         String observation
) {}
