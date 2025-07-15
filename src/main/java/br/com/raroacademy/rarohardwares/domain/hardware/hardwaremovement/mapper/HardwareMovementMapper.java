package br.com.raroacademy.rarohardwares.domain.hardware.hardwaremovement.mapper;

import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.Hardware;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaremovement.dto.HardwareMovementResponseDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaremovement.entity.HardwareMovement;

import java.util.List;
import java.util.stream.Collectors;

public class HardwareMovementMapper {

    public static HardwareMovementResponseDTO toResponseDTO(HardwareMovement hardwareMovement) {

        List<String> serialsList = hardwareMovement.getHardware()
                .stream()
                .map(Hardware::getSerialNumber)
                .collect(Collectors.toList());

        return new HardwareMovementResponseDTO(
                hardwareMovement.getId(),
                hardwareMovement.getEmployee().getName(),
                serialsList,
                hardwareMovement.getType(),
                hardwareMovement.getDateTimeRequest(),
                hardwareMovement.getObservation()
        );
    }







}
