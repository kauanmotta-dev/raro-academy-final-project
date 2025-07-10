package br.com.raroacademy.rarohardwares.domain.hardware.hardwareshipment.dto;

import br.com.raroacademy.rarohardwares.domain.hardware.hardwaremovement.entity.HardwareMovement;

import java.time.LocalDate;
import java.util.List;

public record HardwareShipmentRequestDTO(
        List<String> hardwareSerialNumber,
        String employeeCFP,
        Long hardwareMovement,
        LocalDate hardwareShipping,
        LocalDate hardwareReceivedDate,
        LocalDate hardwareReturnDate,
        String observation
){}
