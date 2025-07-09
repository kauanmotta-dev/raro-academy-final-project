package br.com.raroacademy.rarohardwares.domain.hardwareregistration.dto;

import br.com.raroacademy.rarohardwares.domain.hardwaremovement.entity.HardwareMovement;

import java.time.LocalDate;
import java.util.List;

public record HardwareRegistrationRequestDTO (
        List<String> hardwareSerialNumber,
        String employeeCFP,
        HardwareMovement hardwareMovement,
        LocalDate hardwareShipping,
        LocalDate HardwareReceivedDate,
        LocalDate HardwareReturnDate,
        String observation
){}
