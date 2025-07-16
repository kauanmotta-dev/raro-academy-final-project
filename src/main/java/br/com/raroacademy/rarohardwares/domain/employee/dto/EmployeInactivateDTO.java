package br.com.raroacademy.rarohardwares.domain.employee.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record EmployeInactivateDTO(

        @NotNull(message = "Contract termination date must be provided")
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")
        @Schema(description = "Employee's contract termination date", example = "30/10/2024")
        LocalDate contractTermination
){
}
