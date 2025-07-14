package br.com.raroacademy.rarohardwares.domain.employee.dto;

public record EmployeeUpdateRequestDTO(

        String name,
        String phoneNumber,
        String zipCode,
        String complement,
        String requiredHardware,
        String unit
) {
}
