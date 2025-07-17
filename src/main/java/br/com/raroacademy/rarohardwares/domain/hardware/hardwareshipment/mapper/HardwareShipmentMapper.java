package br.com.raroacademy.rarohardwares.domain.hardware.hardwareshipment.mapper;

import br.com.raroacademy.rarohardwares.domain.hardware.hardwareshipment.dto.HardwareShipmentResponseDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwareshipment.identity.HardwareShipment;
import org.springframework.stereotype.Component;

@Component
public class HardwareShipmentMapper {

    public HardwareShipmentResponseDTO toResponseDTO(HardwareShipment shipment) {
        return new HardwareShipmentResponseDTO(
                shipment.getId(),
                shipment.getEmployee().getId(),
                shipment.getHardware().getSerialNumber(),
                shipment.getHardwareMovement().getId(),
                shipment.getHardwareShippingDate(),
                shipment.getHardwareEmployeeReceivedDate(),
                shipment.getHardwareReturnDate(),
                shipment.getObservation()
        );
    }
}
