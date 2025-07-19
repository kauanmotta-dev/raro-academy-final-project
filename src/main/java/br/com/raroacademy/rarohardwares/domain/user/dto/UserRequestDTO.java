package br.com.raroacademy.rarohardwares.domain.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserRequestDTO(
        @NotBlank
        @Schema(description = "User name", example = "Lucas Silva")
        String name,

        @NotBlank
        @Schema(description = "User email", example = "Your@gmail.com")
        @Email(message = "invalid email")
        String email,

        @NotBlank
        @Size(min = 6, message = "The password must contain 6 characters")
        @Schema(description = "User password", example = "Secretkey")
        String password
) {
}
