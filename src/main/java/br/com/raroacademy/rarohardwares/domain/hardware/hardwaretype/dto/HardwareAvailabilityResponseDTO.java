package br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.dto;

import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.entity.HardwareTypes;

import java.util.List;

public record HardwareAvailabilityResponseDTO(
        Integer availableAmount,
        HardwareTypes hardwareTypes,
        List<String> availableHardwareIds // Mudar pra Int depois da correção da chave primária de Hardware.java, que no momento está equivocadamente settada como um String (serial number)!


) {}
