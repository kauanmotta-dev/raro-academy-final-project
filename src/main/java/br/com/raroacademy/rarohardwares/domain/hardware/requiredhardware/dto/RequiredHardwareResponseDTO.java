package br.com.raroacademy.rarohardwares.domain.hardware.requiredhardware.dto;

import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.HardwareStatus;

import java.time.LocalDate;

public record RequiredHardwareResponseDTO(
        Long idRequiredHardware,
        Long idEmployee,
        Long idType,
        Integer quantityNeeded
) {
}
