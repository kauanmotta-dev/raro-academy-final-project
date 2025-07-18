package br.com.raroacademy.rarohardwares.domain.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record UserResponseDTO(

        @Schema(description = "User id", example = "12")
        long id,

        @Schema(description = "User name", example = "Lucas Silva")
        String name,

        @Schema(description = "User email", example = "Your@gmail.com")
        String email
) {
}
