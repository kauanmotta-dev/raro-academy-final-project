package br.com.raroacademy.rarohardwares.domain.hardware.hardwaremovement.dto;

import br.com.raroacademy.rarohardwares.domain.hardware.hardwaremovement.entity.TypeMovement;

import java.time.LocalDateTime;
import java.util.List;

public record HardwareMovementResponseDTO(

        Long id,
        String employeeName,
        List<String> hardwareSerialNumber,
        TypeMovement type,
        LocalDateTime dateTimeResquest,
        String observation
) {}
