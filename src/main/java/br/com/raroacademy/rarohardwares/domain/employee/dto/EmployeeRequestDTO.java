package br.com.raroacademy.rarohardwares.domain.employee.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record EmployeeRequestDTO(
        @NotBlank String cpf,
        @NotBlank String name,
        @NotBlank String cep,
        @NotNull String numero,
        String complemento,
        @NotNull String phoneNumber
) {
}
