package br.com.raroacademy.rarohardwares.domain.hardware.dto;

import java.time.LocalDate;

public record HardwareResponseDTO(

        String serialNumber,
        String model,
        String brand,
        LocalDate dateAcquisition,
        String specifications,
        LocalDate usageTime,
        boolean damaged,
        boolean active

) {
}
