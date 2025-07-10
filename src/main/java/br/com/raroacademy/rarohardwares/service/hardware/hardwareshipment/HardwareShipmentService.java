package br.com.raroacademy.rarohardwares.service.hardware.hardwareshipment;

import br.com.raroacademy.rarohardwares.domain.employee.entity.Employee;
import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.Hardware;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwareshipment.dto.HardwareShipmentRequestDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwareshipment.dto.HardwareShipmentResponseDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwareshipment.identity.HardwareShipment;
import br.com.raroacademy.rarohardwares.repository.employee.EmployeeRepository;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareRepository;
import br.com.raroacademy.rarohardwares.repository.hardwareshipment.HardwareShipmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HardwareShipmentService {

    private final HardwareShipmentRepository hardwareShipmentRepository;
    private final HardwareRepository hardwareRepository;
    private final EmployeeRepository employeeRepository;

    public HardwareShipmentResponseDTO registerHardwareMovement (HardwareShipmentRequestDTO dto){

        List<Hardware> hardwares = hardwareRepository.findBySerialNumber(dto.hardwareSerialNumber());

        Employee employee = employeeRepository.findByCPF(dto.employeeCFP());

        HardwareShipment shipment = new HardwareShipment();
        shipment.setEmployee(employee);
        shipment.setHardware(hardwares);
        shipment.setHardwareMovement(dto.hardwareMovement());
        shipment.setObservation(dto.observation());

        hardwareShipmentRepository.save(shipment);

        return new HardwareShipmentResponseDTO(
                shipment.getId(),
                employee.getName(),
                dto.hardwareSerialNumber(),
                dto.hardwareMovement(),
                dto.hardwareShipping(),
                null,
                null,
                dto.observation()
                );
    }

    public List<HardwareShipmentResponseDTO> listAllShipment(){
        return hardwareShipmentRepository.findAll().stream()
                .map(register -> new HardwareShipmentResponseDTO(
                        register.getId(),
                        register.getEmployee().getName(),
                        register.getHardware().stream().map(Hardware::getSerialNumber).toList(),
                        register.getHardwareMovement(),
                        register.getHardwareShipping(),
                        register.getHardwareReceivedDate(),
                        register.getHardwareReturnDate(),
                        register.getObservation()
                )).toList();
    }
}