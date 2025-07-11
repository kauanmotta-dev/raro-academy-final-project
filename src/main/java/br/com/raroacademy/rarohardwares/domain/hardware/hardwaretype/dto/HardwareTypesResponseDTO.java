package br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.dto;

public record HardwareTypesResponseDTO(
        Long id,
        String name,
        Integer minimumStock
) {}

