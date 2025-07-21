package br.com.raroacademy.rarohardwares.domain.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record ForgotPasswordRequestDTO(

        @Schema(description = "User email", example = "Your@gmail.com")
        String email) {}
