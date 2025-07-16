package br.com.raroacademy.rarohardwares.domain.employee.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

public record EmployeContractDTO (
        @Schema(description = "Employee's contract termination data", example = "30/10/2024")
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")
        LocalDate contractTermination
){
}
