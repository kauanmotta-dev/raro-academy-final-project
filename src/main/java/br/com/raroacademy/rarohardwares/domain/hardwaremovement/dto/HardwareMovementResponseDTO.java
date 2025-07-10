package br.com.raroacademy.rarohardwares.domain.hardwaremovement.dto;

import br.com.raroacademy.rarohardwares.domain.hardware.entity.Hardware;
import br.com.raroacademy.rarohardwares.domain.hardwaremovement.entity.TypeMovement;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

public record HardwareMovementResponseDTO(

        Long id,
        String employeeName,
        List<String> hardwareSerialNumber,
        TypeMovement type,
        LocalDateTime dateTime,
        String observation
) {}
