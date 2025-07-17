package br.com.raroacademy.rarohardwares.domain.employee.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record EmployeReactivateDTO(

        @NotNull(message = "Contract start date must be provided")
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")
        @Schema(description = "Employee's contract start date", example = "30/12/2024")
        LocalDate contractStart,
        @Schema(description = "Employee's contract termination date", example = "01/01/2025")
        LocalDate terminationStart
){
}
