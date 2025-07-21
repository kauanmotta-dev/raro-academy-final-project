package br.com.raroacademy.rarohardwares.service.hardware;

import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.Hardware;
import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.HardwareStatus;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaremovement.entity.HardwareMovement;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwareshipment.dto.HardwareShipmentResponseDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwareshipment.identity.HardwareShipment;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwareshipment.mapper.HardwareShipmentMapper;
import br.com.raroacademy.rarohardwares.exception.hardware.HardwareMovementNotFoundException;
import br.com.raroacademy.rarohardwares.exception.hardware.HardwareShipmentNotFoundException;
import br.com.raroacademy.rarohardwares.exception.hardware.InvalidDateException;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareMovementRepository;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareShipmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class HardwareShipmentService {

    private final HardwareShipmentRepository hardwareShipmentRepository;
    private final HardwareShipmentMapper mapper;
    private final RequiredHardwareService requiredHardwareService;
    private final HardwareMovementRepository hardwareMovementRepository;


    protected List<HardwareShipmentResponseDTO> registerHardwareMovement (HardwareMovement hardwareMovement){
        log.info("Starting hardware shipment registration for employee CPF: {}", hardwareMovement.getEmployee().getCpf());

        List<Hardware> hardwares = hardwareMovement.getHardware();

        List<HardwareShipmentResponseDTO> responseDTO = new ArrayList<>();

        for (Hardware hardware : hardwares) {
            hardware.setStatus(HardwareStatus.UNAVAILABLE);
            log.info("Hardware {} {} {} has been marked as UNAVAILABLE!", hardware.getModel(), hardware.getBrand(), hardware.getSerialNumber());

            HardwareShipment shipment = new HardwareShipment();
            shipment.setEmployee(hardwareMovement.getEmployee());
            shipment.setHardware(hardware);
            shipment.setHardwareMovement(hardwareMovement);
            shipment.setObservation(hardwareMovement.getObservation());
            shipment.setHardwareShippingDate(LocalDate.now());

            hardwareShipmentRepository.save(shipment);
            log.info("Saved shipment with ID: {} for hardware serial: {}", shipment.getId(), hardware.getSerialNumber());

            responseDTO.add(mapper.toResponseDTO(shipment));
        }

        log.info("Hardware shipment registration completed for employee CPF: {}", hardwareMovement.getEmployee().getCpf());
        return responseDTO;
    }

    public void markAsHardwareShipmentEmployeeReceived(Long hardwareMovementId){
        log.info("Marking shipments as received for HardwareMovement ID: {}", hardwareMovementId);

        List<HardwareShipment> shipments = hardwareShipmentRepository.findByHardwareMovement_Id(hardwareMovementId);
        if(shipments.isEmpty()){
            log.warn("No shipments found for HardwareMovement ID: {}", hardwareMovementId);
            throw new HardwareShipmentNotFoundException("Hardware Shipment not found!");
        }

        for(HardwareShipment shipment : shipments){
            shipment.setHardwareEmployeeReceivedDate(LocalDate.now());
            if (shipment.getHardwareShippingDate().isAfter(shipment.getHardwareEmployeeReceivedDate())) {
                log.error("Employee Received date {} is before shipping date {} for shipment ID {}", shipment.getHardwareEmployeeReceivedDate(), shipment.getHardwareShippingDate(), shipment.getId());
                throw new InvalidDateException("Employee Received date cannot be before shipping date!");
            }
            log.info("Shipment ID {} marked as received with date {}", shipment.getId(), shipment.getHardwareEmployeeReceivedDate());
        }
            hardwareShipmentRepository.saveAll(shipments);

        HardwareMovement hardwareMovement = hardwareMovementRepository.findById(hardwareMovementId)
                .orElseThrow(() -> {
                    log.warn("HardwareMovement with ID {} not found", hardwareMovementId);
                    return new HardwareMovementNotFoundException(
                            "Hardware Movement with ID " + hardwareMovementId + " not found.");
                });
        hardwareMovement.getHardware().forEach(hardware -> requiredHardwareService.deleteRequiredHardware(hardware.getHardwareType().getIdType()));
        log.info("Required Hardware has been delete from employee witch cpf: {}", hardwareMovement.getEmployee().getCpf());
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
            if (shipment.getHardwareEmployeeReceivedDate().isAfter(shipment.getHardwareReturnDate())) {
                log.error("Return date {} is before Employee Received date {} for shipment ID {}", shipment.getHardwareReturnDate(), shipment.getHardwareEmployeeReceivedDate(), shipment.getId());
                throw new InvalidDateException("Return date cannot be before Employee Received date!");
            }
            log.info("Shipment ID {} marked as returned with date {}", shipment.getId(), shipment.getHardwareReturnDate());
        }
        hardwareShipmentRepository.saveAll(shipments);
    }

    public void markAsHardwareShipmentInstitutionReceived(Long hardwareMovementId){
        log.info("Marking shipments as received in Institution for HardwareMovement ID: {}", hardwareMovementId);

        List<HardwareShipment> shipments = hardwareShipmentRepository.findByHardwareMovement_Id(hardwareMovementId);
        if(shipments.isEmpty()){
            log.warn("No shipments found for HardwareMovement ID: {}", hardwareMovementId);
            throw new HardwareShipmentNotFoundException("Hardware Shipment not found!");
        }

        for(HardwareShipment shipment : shipments){
            shipment.setHardwareInstitutionReceivedDate(LocalDate.now());
            if (shipment.getHardwareReturnDate().isAfter(shipment.getHardwareInstitutionReceivedDate())) {
                log.error("Institution Received date {} is before return date {} for shipment ID {}", shipment.getHardwareInstitutionReceivedDate(), shipment.getHardwareReturnDate(), shipment.getId());
                throw new InvalidDateException("Institution Received date cannot be before Return date!");
            }
            log.info("Shipment ID {} marked as return in Institution with date {}", shipment.getId(), shipment.getHardwareInstitutionReceivedDate());

            shipment.getHardware().setStatus(HardwareStatus.AVAILABLE);
            log.info("Hardware {} {} {} has been marked as AVAILABLE!",
                    shipment.getHardware().getModel(),
                    shipment.getHardware().getBrand(),
                    shipment.getHardware().getSerialNumber());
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