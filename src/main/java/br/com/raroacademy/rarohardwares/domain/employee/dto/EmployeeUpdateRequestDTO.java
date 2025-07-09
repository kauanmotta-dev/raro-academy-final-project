package br.com.raroacademy.rarohardwares.domain.employee.dto;

public record EmployeeUpdateRequestDTO(
        String name,
        String phoneNumber,
        String cep,
        String complemento,
        String numero
) {
}
