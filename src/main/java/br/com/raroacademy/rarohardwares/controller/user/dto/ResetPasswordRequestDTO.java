package br.com.raroacademy.rarohardwares.controller.user.dto;

public record ResetPasswordRequestDTO(String resetToken, String newPassword) {}
