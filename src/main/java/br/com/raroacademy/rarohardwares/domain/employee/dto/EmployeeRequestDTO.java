package br.com.raroacademy.rarohardwares.domain.employee.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.hibernate.validator.constraints.br.CPF;

import java.time.LocalDate;

public record EmployeeRequestDTO(

        String id,
        @NotBlank
        @CPF(message = "Invalid CPF")
        @Pattern(regexp = "\\d{11}", message = "CPF must contain only numbers")
        String cpf,
        @NotBlank
        String name,
        @NotNull(message = "Contract start date must not be null")
        LocalDate contractStart,
        @NotBlank
        String zipCode,
        String unit,
        String complement,
        @Pattern(regexp = "\\(\\d{2}\\) \\d{5}-\\d{4}|\\(\\d{2}\\) \\d{4}-\\d{4}",
                 message = "Invalid phone format. Use (99) 99999-9999 or (99) 9999-9999")
        String phoneNumber,
        @NotBlank
        String requiredHardware
) {
}

