package br.com.raroacademy.rarohardwares.domain.hardwaremovement.dto;

import br.com.raroacademy.rarohardwares.domain.hardware.entity.Hardware;
import br.com.raroacademy.rarohardwares.domain.hardwaremovement.entity.TypeMovement;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

public record HardwareMovementResponseDTO(

        Long id,
        String employeeName,
        String hardwareSerialNumber,
        TypeMovement type,
        LocalDateTime dateTime,
        String observation
) {}
