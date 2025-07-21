package br.com.raroacademy.rarohardwares.domain.hardware.hardwareshipment.dto;

import java.time.LocalDate;

public record HardwareShipmentResponseDTO(
        Long id,
        Long employeeId,
        String hardwareSerialNumber,
        Long hardwareMovement,
        LocalDate hardwareShipping,
        LocalDate hardwareReceivedDate,
        LocalDate hardwareReturnDate,
        String observation
) {
}
