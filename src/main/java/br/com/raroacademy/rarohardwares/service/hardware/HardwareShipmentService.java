package br.com.raroacademy.rarohardwares.service.hardware;

import br.com.raroacademy.rarohardwares.domain.employee.entity.Employee;
import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.Hardware;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaremovement.entity.HardwareMovement;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwareshipment.dto.HardwareShipmentRequestDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwareshipment.dto.HardwareShipmentResponseDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwareshipment.identity.HardwareShipment;
import br.com.raroacademy.rarohardwares.repository.employee.EmployeeRepository;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareRepository;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareMovementRepository;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareShipmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class HardwareShipmentService {

    private final HardwareShipmentRepository hardwareShipmentRepository;
    private final HardwareRepository hardwareRepository;
    private final EmployeeRepository employeeRepository;
    private final HardwareMovementRepository hardwareMovementRepository;

    protected HardwareShipmentResponseDTO registerHardwareMovement (HardwareShipmentRequestDTO dto){

        List<Hardware> hardwares = hardwareRepository.findBySerialNumber(dto.hardwareSerialNumber());

        Employee employee = employeeRepository.findByCPF(dto.employeeCFP());

        HardwareMovement movement = hardwareMovementRepository.findById(dto.hardwareMovement()).get();

        HardwareShipment shipment = new HardwareShipment();
        shipment.setEmployee(employee);
        shipment.setHardware(hardwares);
        shipment.setHardwareMovement(movement);
        shipment.setObservation(dto.observation());

        hardwareShipmentRepository.save(shipment);

        return new HardwareShipmentResponseDTO(
                shipment.getId(),
                employee.getName(),
                dto.hardwareSerialNumber(),
                movement.getId(),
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
                        register.getHardwareMovement().getId(),
                        register.getHardwareShipping(),
                        register.getHardwareReceivedDate(),
                        register.getHardwareReturnDate(),
                        register.getObservation()
                )).toList();
    }


    public void markAsShipped(Long hardwareMovementId){

        HardwareMovement hardwareMovement = hardwareMovementRepository.findById(hardwareMovementId)
                .orElseThrow(() -> new IllegalStateException("Hardware Movement not found!"));

        HardwareShipment hardwareShipment = hardwareShipmentRepository.findByHardwareMovement(hardwareMovement)
                .orElseThrow(() -> new IllegalStateException("Hardware Shipment not found!"));

        hardwareShipment.setHardwareShipping(LocalDate.now());
    }


    public void markAsReceived (Long hardwareMovementId){

        HardwareMovement hardwareMovement = hardwareMovementRepository.findById(hardwareMovementId)
                .orElseThrow(() -> new IllegalStateException("Hardware Movement not found!"));

        HardwareShipment hardwareShipment = hardwareShipmentRepository.findByHardwareMovement(hardwareMovement)
                .orElseThrow(() -> new IllegalStateException("Hardware Shipment not found!"));

        hardwareShipment.setHardwareReceivedDate(LocalDate.now());
    }

    public void markAsReturned (Long hardwareMovementId){

        HardwareMovement hardwareMovement = hardwareMovementRepository.findById(hardwareMovementId)
                .orElseThrow(() -> new IllegalStateException("Hardware Movement not found!"));

        HardwareShipment hardwareShipment = hardwareShipmentRepository.findByHardwareMovement(hardwareMovement)
                .orElseThrow(() -> new IllegalStateException("Hardware Shipment not found!"));

        hardwareShipment.setHardwareReceivedDate(LocalDate.now());
    }

    public HardwareShipmentResponseDTO getHardwareMovementById (Long hardwareMovementId){

        HardwareMovement hardwareMovement = hardwareMovementRepository.findById(hardwareMovementId)
                .orElseThrow(() -> new IllegalStateException("Hardware Movement not found!"));

        HardwareShipment hardwareShipment = hardwareShipmentRepository.findByHardwareMovement(hardwareMovement)
                .orElseThrow(() -> new IllegalStateException("Hardware Shipment not found!"));

        return new HardwareShipmentResponseDTO(
                hardwareShipment.getId(),
                hardwareShipment.getEmployee().getName(),
                hardwareShipment.getHardware().stream().map(Hardware::getSerialNumber).toList(),
                hardwareMovement.getId(),
                hardwareShipment.getHardwareShipping(),
                hardwareShipment.getHardwareReceivedDate(),
                hardwareShipment.getHardwareReturnDate(),
                hardwareShipment.getObservation()
        );
    }
}