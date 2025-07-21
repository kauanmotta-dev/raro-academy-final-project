package br.com.raroacademy.rarohardwares.domain.hardware.hardware.dto;

import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.HardwareStatus;

import java.time.LocalDate;
import java.util.Map;

public record HardwareResponseDTO(

        String serialNumber,
        String model,
        String brand,
        LocalDate dateAcquisition,
        Map<String, String> specifications,
        Long usageTime,
        HardwareStatus status
) {
}
