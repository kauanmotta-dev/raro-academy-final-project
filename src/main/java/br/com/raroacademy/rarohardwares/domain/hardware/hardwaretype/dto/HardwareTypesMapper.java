package br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.dto;

import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.entity.HardwareTypes;

public class HardwareTypesMapper {
    public static HardwareTypes requestDTOToHardwareTypes(HardwareTypesRequestDTO dto) {
        HardwareTypes entity = new HardwareTypes();
        entity.setName(dto.name());
        entity.setMinimumStock(dto.minimumStock());
        return entity;
    }

    public static HardwareTypesResponseDTO hardwareTypesToResponseDTO(HardwareTypes hardwareTypes) {
        HardwareTypesResponseDTO response = new HardwareTypesResponseDTO(hardwareTypes.getIdType(), hardwareTypes.getName(), hardwareTypes.getMinimumStock());
        return response;
    }

}
