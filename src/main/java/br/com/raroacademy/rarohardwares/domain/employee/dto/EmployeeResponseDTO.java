package br.com.raroacademy.rarohardwares.domain.employee.dto;

import br.com.raroacademy.rarohardwares.domain.address.dto.AddressResponseDTO;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.util.List;

public record EmployeeResponseDTO (

        @Schema(description = "Employee cadaster id ", example = "15")
        Long id,

        @Schema(description = "Employee CPF", example = "12345678910")
        String cpf,

        @Schema(description = "Employee name", example = "José dos Santos")
        String name,

        @Schema(description = "Employee's contact phone number", example = "(11) 98765-4321")
        String phoneNumber,

        @Schema(description = "Employee date start contract", example = "10/07/2024")
        LocalDate contractStart,

        @Schema(description = "Employee date end contract", example = "15/10/2025")
        LocalDate contractTermination,

        @Schema(description = "Employee address residence")
        List<AddressResponseDTO> adresses
) {
}
