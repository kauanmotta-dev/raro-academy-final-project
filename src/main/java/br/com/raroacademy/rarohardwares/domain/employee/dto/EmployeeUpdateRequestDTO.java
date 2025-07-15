package br.com.raroacademy.rarohardwares.domain.employee.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record EmployeeUpdateRequestDTO(

        @NotBlank(message = "Name must not be blank")
        @Schema(description = "Employee name", example = "José dos Santos")
        String name,

        @NotBlank(message = "Phone number must not be blank")
        @Pattern(
                regexp = "\\(\\d{2}\\) \\d{5}-\\d{4}|\\(\\d{2}\\) \\d{4}-\\d{4}",
                message = "Invalid phone format. Use (99) 99999-9999 or (99) 9999-9999"
        )
        @Schema(description = "Employee number phone", example = "(99) 99999-9999")
        String phoneNumber,

        @NotBlank(message = "Zip code must not be blank")
        @Schema(description = "Employee zipcode address", example = "81000-000")
        String zipCode,

        @NotBlank(message = "Complement must not be blank")
        @Schema(description = "Complement of employee address", example = "House 2")
        String complement,

        @NotBlank(message = "Required hardware must not be blank")
        @Schema(description = "Employee required work hardware", example = "Computer, Monitor, Smartphone IOS")
        String requiredHardware,

        @NotBlank(message = "Unit must not be blank")
        @Schema(description = "Residence number", example = "10")
        String unit
) {
}
