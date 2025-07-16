package br.com.raroacademy.rarohardwares.domain.user.dto;

public record ResetPasswordRequestDTO(String resetToken, String newPassword) {}
