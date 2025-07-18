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
        @CPF(message = "Invalid CPF format")
        @Pattern(regexp = "\\d{11}", message = "CPF must contain exactly 11 numeric digits")
        @Schema(description = "Brazilian individual taxpayer registry number (CPF)", example = "12345678910")
        String cpf,

        @NotBlank
        @Schema(description = "Full name of the employee", example = "José dos Santos")
        String name,

        @NotNull(message = "Contract start date is required")
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")
        @Schema(description = "Start date of the employee's contract in dd/MM/yyyy format", example = "10/07/2024")
        LocalDate contractStart,

        @NotBlank
        @Schema(description = "ZIP code of the employee's residence", example = "81000000")
        String zipCode,

        @Schema(description = "Residence or building number", example = "10")
        String unit,

        @Schema(description = "Additional address information", example = "House 2")
        String complement,

        @Pattern(
                regexp = "\\(\\d{2}\\) \\d{5}-\\d{4}|\\(\\d{2}\\) \\d{4}-\\d{4}",
                message = "Invalid phone number format. Use (99) 99999-9999 or (99) 9999-9999"
        )
        @Schema(description = "Employee's contact phone number", example = "(11) 98765-4321")
        String phoneNumber

//        @NotBlank
//        @Schema(description = "List of hardware required for the employee to perform their work", example = "Laptop, Monitor, iPhone")
//        String requiredHardware
) {
}

