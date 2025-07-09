package br.com.raroacademy.rarohardwares.domain.employee.dto;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.JoinColumn;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record EmployeeRequestDTO(
        @NotBlank
        String cpf,
        @NotBlank
        String name,
        @NotBlank
        String zipCode,
        @NotNull
        String unit,
        String complement,
        String phoneNumber,
        @NotBlank
        String requiredHardware
) {
}

