package br.com.raroacademy.rarohardwares.domain.user.dto;

public record UpdateUserRequestDTO(
    String name,
    String oldPassword,
    String newPassword
) {}
