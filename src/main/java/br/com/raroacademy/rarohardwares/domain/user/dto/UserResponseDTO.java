package br.com.raroacademy.rarohardwares.domain.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record UserResponseDTO(

        @Schema(description = "User name", example = "Lucas Silva")
        String name,

        @Schema(description = "User password", example = "Secretkey")
         String password
){}
