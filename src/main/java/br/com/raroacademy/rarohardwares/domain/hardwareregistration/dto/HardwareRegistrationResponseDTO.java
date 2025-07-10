package br.com.raroacademy.rarohardwares.domain.hardwareregistration.dto;

import br.com.raroacademy.rarohardwares.domain.employee.entity.Employee;
import br.com.raroacademy.rarohardwares.domain.hardware.entity.Hardware;
import br.com.raroacademy.rarohardwares.domain.hardwaremovement.entity.HardwareMovement;
import jakarta.persistence.Column;
import jakarta.persistence.ManyToOne;

import java.time.LocalDate;
import java.util.List;

public record HardwareRegistrationResponseDTO(
        Long id,
        String employeeName,
        List<String> hardwareSerialNumber,
        HardwareMovement hardwareMovement,
        LocalDate hardwareShipping,
        LocalDate HardwareReceivedDate,
        LocalDate HardwareReturnDate,
        String observation
) {
}
