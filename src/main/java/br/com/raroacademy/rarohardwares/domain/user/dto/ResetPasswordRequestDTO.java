package br.com.raroacademy.rarohardwares.domain.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record ResetPasswordRequestDTO(

        @Schema(description = "User password reset token", example = "1c7c34f0-ff2c-40dc-92c5-fdb39c0bd6b7")
        String resetToken,

        @Schema(description = "New user password", example = "Newsecretkey")
        String newPassword) {}
