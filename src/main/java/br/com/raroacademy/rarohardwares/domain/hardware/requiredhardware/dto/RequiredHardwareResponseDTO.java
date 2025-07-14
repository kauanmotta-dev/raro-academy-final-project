package br.com.raroacademy.rarohardwares.domain.hardware.requiredhardware.dto;

public record RequiredHardwareResponseDTO(
        Long idRequiredHardware,
        Long idEmployee,
        Long idType,
        Integer quantityNeeded
) {
}
