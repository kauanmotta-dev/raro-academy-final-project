package br.com.raroacademy.rarohardwares.domain.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record CreateUserRequestDTO(
        @Schema(description = "User name", example = "Lucas Silva")
        String name,

        @Schema(description = "User email", example = "Your@gmail.com")
        String email,

        @Schema(description = "User password", example = "Secretkey")
        String password) {}
