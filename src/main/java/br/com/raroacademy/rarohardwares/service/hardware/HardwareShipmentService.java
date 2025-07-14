package br.com.raroacademy.rarohardwares.service.hardware;

import br.com.raroacademy.rarohardwares.domain.employee.entity.Employee;
import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.Hardware;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaremovement.entity.HardwareMovement;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwareshipment.dto.HardwareShipmentRequestDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwareshipment.dto.HardwareShipmentResponseDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwareshipment.identity.HardwareShipment;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwareshipment.mapper.HardwareShipmentMapper;
import br.com.raroacademy.rarohardwares.exception.hardware.HardwareShipmentNotFoundException;
import br.com.raroacademy.rarohardwares.exception.hardware.InvalidDateException;
import br.com.raroacademy.rarohardwares.repository.employee.EmployeeRepository;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareRepository;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareMovementRepository;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareShipmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class HardwareShipmentService {

    private final HardwareShipmentRepository hardwareShipmentRepository;
    private final HardwareRepository hardwareRepository;
    private final EmployeeRepository employeeRepository;
    private final HardwareMovementRepository hardwareMovementRepository;
    private final HardwareShipmentMapper mapper;


    protected List<HardwareShipmentResponseDTO> registerHardwareMovement (HardwareShipmentRequestDTO dto){
        log.info("Registering hardware shipment for employee CPF: {}", dto.employeeCPF());


        List<Hardware> hardwares = hardwareRepository.findBySerialNumber(dto.hardwareSerialNumber());

        Optional<Employee> employee = employeeRepository.findByCpf(dto.employeeCPF());

        HardwareMovement movement = hardwareMovementRepository.findById(dto.hardwareMovement()).get();

        List<HardwareShipmentResponseDTO> responseDTO = new ArrayList<>();

        for (Hardware hardware : hardwares) {
            HardwareShipment shipment = new HardwareShipment();
            shipment.setEmployee(employee);
            shipment.setHardware(hardware);
            shipment.setHardwareMovement(movement);
            shipment.setObservation(dto.observation());
            shipment.setHardwareShipping(dto.hardwareShipping());

            hardwareShipmentRepository.save(shipment);
            log.info("Saved shipment with ID: {} for hardware serial: {}", shipment.getId(), hardware.getSerialNumber());

            responseDTO.add(mapper.toResponseDTO(shipment));
        }

        log.info("Completed hardware shipment registration for employee CPF: {}", dto.employeeCPF());
        return responseDTO;
    }

    public void markAsHardwareShipmentReceived(Long hardwareMovementId){
        log.info("Marking shipments as received for HardwareMovement ID: {}", hardwareMovementId);

        List<HardwareShipment> shipments = hardwareShipmentRepository.findByHardwareMovement_Id(hardwareMovementId);
        if(shipments.isEmpty()){
            log.warn("No shipments found for HardwareMovement ID: {}", hardwareMovementId);
            throw new HardwareShipmentNotFoundException("Hardware Shipment not found!");
        }

        for(HardwareShipment shipment : shipments){
            shipment.setHardwareReceivedDate(LocalDate.now());
            if (shipment.getHardwareShipping() != null && shipment.getHardwareShipping().isAfter(shipment.getHardwareReceivedDate())) {
                log.error("Received date {} is before shipping date {} for shipment ID {}", shipment.getHardwareReceivedDate(), shipment.getHardwareShipping(), shipment.getId());
                throw new InvalidDateException("Received date cannot be before shipping date!");
            }
            log.info("Shipment ID {} marked as received with date {}", shipment.getId(), shipment.getHardwareReceivedDate());
        }
            hardwareShipmentRepository.saveAll(shipments);
    }

    public void markAsHardwareShipmentReturned(Long hardwareMovementId){
        log.info("Marking shipments as returned for HardwareMovement ID: {}", hardwareMovementId);

        List<HardwareShipment> shipments = hardwareShipmentRepository.findByHardwareMovement_Id(hardwareMovementId);
        if(shipments.isEmpty()){
            log.warn("No shipments found for HardwareMovement ID: {}", hardwareMovementId);
            throw new HardwareShipmentNotFoundException("Hardware Shipment not found!");
        }

        for(HardwareShipment shipment : shipments){
            shipment.setHardwareReturnDate(LocalDate.now());
            if (shipment.getHardwareShipping() != null && shipment.getHardwareShipping().isAfter(shipment.getHardwareReturnDate())) {
                log.error("Return date {} is before shipping date {} for shipment ID {}", shipment.getHardwareReturnDate(), shipment.getHardwareShipping(), shipment.getId());
                throw new InvalidDateException("Return date cannot be before shipping date!");
            }
            log.info("Shipment ID {} marked as returned with date {}", shipment.getId(), shipment.getHardwareReturnDate());
        }

        hardwareShipmentRepository.saveAll(shipments);
    }

    public List<HardwareShipmentResponseDTO> getHardwareShipmentByHardwareMovementId(Long hardwareMovementId) {
        log.info("Fetching shipments for HardwareMovement ID: {}", hardwareMovementId);

        List<HardwareShipment> shipments = hardwareShipmentRepository.findByHardwareMovement_Id(hardwareMovementId);
        if (shipments.isEmpty()) {
            log.warn("No shipments found for HardwareMovement ID: {}", hardwareMovementId);
            throw new HardwareShipmentNotFoundException("Hardware Shipment not found!");
        }

        List<HardwareShipmentResponseDTO> responseDTO = shipments.stream()
                .map(mapper::toResponseDTO)
                .toList();

        log.info("Found {} shipments for HardwareMovement ID: {}", responseDTO.size(), hardwareMovementId);
        return responseDTO;
    }

    public List<HardwareShipmentResponseDTO> listAllShipment() {
        log.info("Fetching all hardware shipments");

        List<HardwareShipmentResponseDTO> allShipments = hardwareShipmentRepository.findAll().stream()
                .map(mapper::toResponseDTO)
                .toList();

        log.info("Total shipments found: {}", allShipments.size());
        return allShipments;
    }
}