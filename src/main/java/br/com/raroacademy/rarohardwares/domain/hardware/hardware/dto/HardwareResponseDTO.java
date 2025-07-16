package br.com.raroacademy.rarohardwares.domain.hardware.hardware.dto;

import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.HardwareStatus;

import java.time.LocalDate;

public record HardwareResponseDTO(

        String serialNumber,
        String model,
        String brand,
        LocalDate dateAcquisition,
        String specifications,
        Integer usageTime,
        HardwareStatus status
) {
}
