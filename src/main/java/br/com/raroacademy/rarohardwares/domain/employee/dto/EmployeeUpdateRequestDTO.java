package br.com.raroacademy.rarohardwares.domain.employee.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record EmployeeUpdateRequestDTO(

        @NotBlank(message = "Name must not be blank")
        @Schema(description = "Full name of the employee", example = "José dos Santos")
        String name,

        @NotBlank(message = "Phone number must not be blank")
        @Pattern(
                regexp = "\\(\\d{2}\\) \\d{5}-\\d{4}|\\(\\d{2}\\) \\d{4}-\\d{4}",
                message = "Invalid phone number format. Use (99) 99999-9999 or (99) 9999-9999"
        )
        @Schema(description = "Employee's contact phone number", example = "(11) 98765-4321")
        String phoneNumber,

        @NotBlank(message = "ZIP code must not be blank")
        @Schema(description = "ZIP code of the employee's address", example = "81000-000")
        String zipCode,

        @NotBlank(message = "Address complement must not be blank")
        @Schema(description = "Additional information for the employee's address", example = "House 2")
        String complement,

//        @NotBlank(message = "Required hardware must not be blank")
//        @Schema(description = "List of hardware the employee needs to perform their job", example = "Laptop, Monitor, iPhone")
//        String requiredHardware,

        @NotBlank(message = "Residence number must not be blank")
        @Schema(description = "Building or house number", example = "10")
        String unit
) {
}
