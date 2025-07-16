package br.com.raroacademy.rarohardwares.domain.employee.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.hibernate.validator.constraints.br.CPF;

import java.time.LocalDate;

public record EmployeeRequestDTO(

        @NotBlank
        @CPF(message = "Invalid CPF")
        @Pattern(regexp = "\\d{11}", message = "CPF must contain only numbers")
        @Schema(description = "Employee CPF", example = "12345678910")
        String cpf,
        @NotBlank
        @Schema(description = "Employee name", example = "José dos Santos")
        String name,
        @NotNull(message = "Contract start date must not be null")
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")
        @Schema(description = "Employee date start contract", example = "10/07/2024")
        LocalDate contractStart,
        @NotBlank
        @Schema(description = "Employee zipcode address", example = "81000000")
        String zipCode,
        @Schema(description = "Residence number", example = "10")
        String unit,
        @Schema(description = "Complement of employee address", example = "House 2")
        String complement,
        @Pattern(regexp = "\\(\\d{2}\\) \\d{5}-\\d{4}|\\(\\d{2}\\) \\d{4}-\\d{4}",
                message = "Invalid phone format. Use (99) 99999-9999 or (99) 9999-9999")
        @Schema(description = "Employee number phone", example = "(99) 99999-9999")
        String phoneNumber,
        @NotBlank
        @Schema(description = "Employee required work hardware", example = "Computer, Monitor, Smartphone IOS")
        String requiredHardware
) {
}

