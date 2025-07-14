package br.com.raroacademy.rarohardwares.service.hardware;

import br.com.raroacademy.rarohardwares.domain.employee.entity.Employee;
import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.Hardware;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaremovement.entity.HardwareMovement;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwareshipment.dto.HardwareShipmentRequestDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwareshipment.dto.HardwareShipmentResponseDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwareshipment.identity.HardwareShipment;
import br.com.raroacademy.rarohardwares.exception.hardware.HardwareMovementNotFoundException;
import br.com.raroacademy.rarohardwares.exception.hardware.HardwareShipmentNotFoundException;
import br.com.raroacademy.rarohardwares.repository.employee.EmployeeRepository;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareRepository;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareMovementRepository;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareShipmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class HardwareShipmentService {

    private final HardwareShipmentRepository hardwareShipmentRepository;
    private final HardwareRepository hardwareRepository;
    private final EmployeeRepository employeeRepository;
    private final HardwareMovementRepository hardwareMovementRepository;

    protected List<HardwareShipmentResponseDTO> registerHardwareMovement (HardwareShipmentRequestDTO dto){

        List<Hardware> hardwares = hardwareRepository.findBySerialNumber(dto.hardwareSerialNumber());

        Optional<Employee> employee = employeeRepository.findByCpf(dto.employeeCFP());

        HardwareMovement movement = hardwareMovementRepository.findById(dto.hardwareMovement()).get();

        List<HardwareShipmentResponseDTO> responseDTO = new ArrayList<>();

        for (Hardware hardware : hardwares) {
            HardwareShipment shipment = new HardwareShipment();
            shipment.setEmployee(employee);
            shipment.setHardware(hardware);
            shipment.setHardwareMovement(movement);
            shipment.setObservation(dto.observation());


            hardwareShipmentRepository.save(shipment);


            responseDTO.add(new HardwareShipmentResponseDTO(
            shipment.getId(),
            employee.getName(),
            hardware.getSerialNumber(),
            movement.getId(),
            dto.hardwareShipping(),
            null,
            null,
            dto.observation()
            ));
        }
        return responseDTO;
    }

    public List<HardwareShipmentResponseDTO> listAllShipment(){
        return hardwareShipmentRepository.findAll().stream()
                .map(register -> new HardwareShipmentResponseDTO(
                        register.getId(),
                        register.getEmployee().getName(),
                        register.getHardware().getSerialNumber(),
                        register.getHardwareMovement().getId(),
                        register.getHardwareShipping(),
                        register.getHardwareReceivedDate(),
                        register.getHardwareReturnDate(),
                        register.getObservation()
                )).toList();
    }


    public void markAsShipped(Long hardwareMovementId){

        HardwareMovement hardwareMovement = hardwareMovementRepository.findById(hardwareMovementId)
                .orElseThrow(() -> new HardwareMovementNotFoundException("Hardware Movement not found!"));

        HardwareShipment hardwareShipment = hardwareShipmentRepository.findByHardwareMovement(hardwareMovement)
                .orElseThrow(() -> new HardwareShipmentNotFoundException("Hardware Shipment not found!"));

        hardwareShipment.setHardwareShipping(LocalDate.now());
    }


    public void markAsReceived (Long hardwareMovementId){

        HardwareMovement hardwareMovement = hardwareMovementRepository.findById(hardwareMovementId)
                .orElseThrow(() -> new HardwareMovementNotFoundException("Hardware Movement not found!"));

        HardwareShipment hardwareShipment = hardwareShipmentRepository.findByHardwareMovement(hardwareMovement)
                .orElseThrow(() -> new HardwareShipmentNotFoundException("Hardware Shipment not found!"));

        hardwareShipment.setHardwareReceivedDate(LocalDate.now());
    }

    public void markAsReturned (Long hardwareMovementId){

        HardwareMovement hardwareMovement = hardwareMovementRepository.findById(hardwareMovementId)
                .orElseThrow(() -> new HardwareMovementNotFoundException("Hardware Movement not found!"));

        HardwareShipment hardwareShipment = hardwareShipmentRepository.findByHardwareMovement(hardwareMovement)
                .orElseThrow(() -> new HardwareShipmentNotFoundException("Hardware Shipment not found!"));

        hardwareShipment.setHardwareReceivedDate(LocalDate.now());
    }

    public HardwareShipmentResponseDTO getHardwareMovementById (Long hardwareMovementId){

        HardwareMovement hardwareMovement = hardwareMovementRepository.findById(hardwareMovementId)
                .orElseThrow(() -> new HardwareMovementNotFoundException("Hardware Movement not found!"));

        HardwareShipment hardwareShipment = hardwareShipmentRepository.findByHardwareMovement(hardwareMovement)
                .orElseThrow(() -> new HardwareShipmentNotFoundException("Hardware Shipment not found!"));

        return new HardwareShipmentResponseDTO(
                hardwareShipment.getId(),
                hardwareShipment.getEmployee().getName(),
                hardwareShipment.getHardware().getSerialNumber(),
                hardwareMovement.getId(),
                hardwareShipment.getHardwareShipping(),
                hardwareShipment.getHardwareReceivedDate(),
                hardwareShipment.getHardwareReturnDate(),
                hardwareShipment.getObservation()
        );
    }
}