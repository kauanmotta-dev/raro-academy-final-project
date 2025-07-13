package br.com.raroacademy.rarohardwares.domain.employee.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;

public record EmployeeUpdateRequestDTO(

        @Schema(description = "Employee name", example = "José dos Santos")
                String name,
        @Pattern(regexp = "\\(\\d{2}\\) \\d{5}-\\d{4}|\\(\\d{2}\\) \\d{4}-\\d{4}",
                message = "Invalid phone format. Use (99) 99999-9999 or (99) 9999-9999")
        @Schema(description = "Employee number phone", example = "(99) 99999-9999")
        String phoneNumber,
        @Schema(description = "Employee zipcode address", example = "81000-000")
        String zipCode,
        @Schema(description = "Complement of employee address", example = "House 2")
        String complement,
        @Schema(description = "Employee required work hardware", example = "Computer, Monitor, Smartphone IOS")
        String requiredHardware,
        @Schema(description = "Residence number", example = "10")
        String unit
) {
}
