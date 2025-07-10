package br.com.raroacademy.rarohardwares.domain.hardware.hardware.dto;

import java.time.LocalDate;

public record HardwareResponseDTO(

        String serialNumber,
        String model,
        String brand,
        LocalDate dateAcquisition,
        String specifications,
        Integer usageTime,
        Boolean damaged,
        Boolean available
) {
}
