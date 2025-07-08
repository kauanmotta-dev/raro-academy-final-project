package br.com.raroacademy.rarohardwares.domain.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserRequestDTO(
        @NotBlank
        String name,

        @NotBlank
        @Email(message = "invalid email")
        String email,

        @NotBlank
        @Size(min = 6, message = "The password must contain 6 characters")
        String password

) {
}
