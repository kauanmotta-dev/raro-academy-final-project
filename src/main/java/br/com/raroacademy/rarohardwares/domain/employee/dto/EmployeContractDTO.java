package br.com.raroacademy.rarohardwares.domain.employee.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

public record EmployeContractDTO (
        @Schema(description = "Employee's contract termination data", example = "2024-10-30")
        LocalDate contractTermination
){
}
