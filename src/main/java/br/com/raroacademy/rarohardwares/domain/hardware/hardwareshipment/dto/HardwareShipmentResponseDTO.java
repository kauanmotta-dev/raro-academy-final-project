package br.com.raroacademy.rarohardwares.domain.hardware.hardwareshipment.dto;

import br.com.raroacademy.rarohardwares.domain.hardware.hardwaremovement.entity.HardwareMovement;

import java.time.LocalDate;
import java.util.List;

public record HardwareShipmentResponseDTO(
        Long id,
        String employeeName,
        List<String> hardwareSerialNumber,
        Long hardwareMovement,
        LocalDate hardwareShipping,
        LocalDate hardwareReceivedDate,
        LocalDate hardwareReturnDate,
        String observation
) {
}
