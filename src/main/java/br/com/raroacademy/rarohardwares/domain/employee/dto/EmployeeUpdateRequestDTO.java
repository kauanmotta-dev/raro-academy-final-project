package br.com.raroacademy.rarohardwares.domain.employee.dto;

import java.util.List;

public record EmployeeUpdateRequestDTO(
        String name,
        String phoneNumber,
        String zipCode,
        String complement,
        String requiredHardware,
        String unit
) {
}
