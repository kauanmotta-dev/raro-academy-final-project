package br.com.raroacademy.rarohardwares.controller.user.dto;

public record UpdateUserRequestDTO(
    String name,
    String oldPassword,
    String newPassword
) {}
