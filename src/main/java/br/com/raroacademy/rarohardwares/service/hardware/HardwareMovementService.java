package br.com.raroacademy.rarohardwares.service.hardware;

import br.com.raroacademy.rarohardwares.domain.employee.entity.Employee;
import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.Hardware;
import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.HardwareStatus;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaremovement.dto.HardwareMovementRequestDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaremovement.dto.HardwareMovementResponseDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaremovement.entity.HardwareMovement;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaremovement.mapper.HardwareMovementMapper;
import br.com.raroacademy.rarohardwares.exception.employee.EmployeeNotFoundException;
import br.com.raroacademy.rarohardwares.exception.hardware.HardwareMovementNotFoundException;
import br.com.raroacademy.rarohardwares.exception.hardware.HardwareNotFoundException;
import br.com.raroacademy.rarohardwares.exception.hardware.HardwareValidationException;
import br.com.raroacademy.rarohardwares.repository.employee.EmployeeRepository;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareMovementRepository;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareRepository;
import br.com.raroacademy.rarohardwares.service.inventorymanager.InventoryManagerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class HardwareMovementService {

    private final EmployeeRepository employeeRepository;
    private final HardwareRepository hardwareRepository;
    private final HardwareMovementRepository hardwareMovementRepository;
    private final HardwareShipmentService hardwareShipmentService;
    private final InventoryManagerService inventoryManagerService;

    public HardwareMovementResponseDTO makeHardwareMovement(HardwareMovementRequestDTO dto) {
        log.info("Starting hardware movement for employee CPF: {}", dto.employeeCPF());

        Employee employee = employeeRepository.findByCpf(dto.employeeCPF())
                .orElseThrow(() -> {
                    log.error("Employee with CPF {} not found", dto.employeeCPF());
                    return new EmployeeNotFoundException("Employee not found!");
                });

        if (employee.isInactive()){
            log.warn("Employee with CPF {} is inactive", dto.employeeCPF());
            throw new EmployeeNotFoundException("The employee is inactive.");
        }

        List<Hardware> hardwares = hardwareRepository.findBySerialNumberIn(dto.hardwareSerialNumber());

        StringBuilder hardwareNotFound = new StringBuilder();
        StringBuilder hardwareUnavailable = new StringBuilder();

        Set<String> serialFound = hardwares.stream()
                .map(Hardware::getSerialNumber)
                .collect(Collectors.toSet());

        dto.hardwareSerialNumber().stream()
                .filter(serial -> !serialFound.contains(serial))
                .forEach(serial -> hardwareNotFound.append("- ").append(serial).append(" not found!\n"));


        hardwares.stream().filter(hardware -> hardware.getStatus() != HardwareStatus.AVAILABLE)
                .forEach(hardware -> hardwareUnavailable.append("- ").append(hardware.getSerialNumber()).append(" is unavailable!\n"));


        StringBuilder error = new StringBuilder("Errors in hardware validation:\n");

        if (!hardwareNotFound.isEmpty()) {
            error.append("\nHardwares not found:\n").append(hardwareNotFound);
        }

        if (!hardwareUnavailable.isEmpty()) {
            error.append("\nHardwares unavaliable:\n").append(hardwareUnavailable);
        }

        boolean errorFound = (!hardwareNotFound.isEmpty() || !hardwareUnavailable.isEmpty());

        if (errorFound) {
            log.warn("Hardware validation failed for CPF {}: {}", dto.employeeCPF(), error.toString());
            throw new HardwareValidationException(error.toString());
        }

        HardwareMovement hardwareMovement = new HardwareMovement();
        hardwareMovement.setHardware(hardwares);
        hardwareMovement.setEmployee(employee);
        hardwareMovement.setType(dto.type());
        hardwareMovement.setDateTimeRequest(LocalDate.now());
        hardwareMovement.setObservation(dto.observation());

        hardwareMovementRepository.save(hardwareMovement);
        log.info("Hardware movement registered with ID: {}", hardwareMovement.getId());

        hardwareShipmentService.registerHardwareMovement(hardwareMovement);
        log.info("Shipment registration started for movement ID: {}", hardwareMovement.getId());

        inventoryManagerService.checkInventoryDemand();
        log.info("Verifying enforcement of minimum stock availability.");

        return HardwareMovementMapper.toResponseDTO(hardwareMovement);
    }

    public HardwareMovementResponseDTO findByHardwareMovementId(Long id) {
        log.info("Fetching hardware movement with ID: {}", id);

        HardwareMovement hardwareMovement = hardwareMovementRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Movement with ID {} not found", id);
                    return new HardwareMovementNotFoundException("HardwareMovement not found!");
                });

        return HardwareMovementMapper.toResponseDTO(hardwareMovement);
    }

    public List<HardwareMovementResponseDTO> findHardwareMovementByEmployeeCPF(String employeeCPF) {
        log.info("Fetching hardware movements for CPF: {}", employeeCPF);

        List<HardwareMovement> hardwareMovementList = hardwareMovementRepository.findByEmployeeCpf(employeeCPF);

        if (hardwareMovementList.isEmpty()) {
            log.warn("No hardware movements found for CPF: {}", employeeCPF);
            throw new br.com.raroacademy.rarohardwares.exception.employee.EmployeeNotFoundException("This CPF has no HardwareMovement!");
        }

        return hardwareMovementList.stream()
                .map(HardwareMovementMapper::toResponseDTO).toList();
    }

    public List<HardwareMovementResponseDTO> findAllHardwareMovement() {
        log.info("Fetching all hardware movements");

        List<HardwareMovement> hardwareMovementList = hardwareMovementRepository.findAll();

        if (hardwareMovementList.isEmpty()) {
            log.warn("No hardware movements found");
            throw new HardwareMovementNotFoundException("There is not Hardware Movement!");
        }

        return hardwareMovementList.stream()
                .map(HardwareMovementMapper::toResponseDTO).toList();
    }

    public HardwareMovementResponseDTO updateHardwareMovement(Long hardwareMovementId, HardwareMovementRequestDTO updateRequest) {
        log.info("Updating hardware movement with ID: {}", hardwareMovementId);

        HardwareMovement hardwareMovement = hardwareMovementRepository.findById(hardwareMovementId)
                .orElseThrow(() -> {
                    log.error("Movement with ID {} not found for update", hardwareMovementId);
                    return new HardwareMovementNotFoundException("HardwareMovement with ID " + hardwareMovementId + " not found!");
                });

        Employee employee = employeeRepository.findByCpf(updateRequest.employeeCPF())
                .orElseThrow(() -> {
                    log.error("Employee with CPF {} not found for update", updateRequest.employeeCPF());
                    return new EmployeeNotFoundException("Employee with CPF " + updateRequest.employeeCPF() + " not found!");
                });
        if (employee.isInactive()){
            throw new EmployeeNotFoundException("The Employee {} is inactive");
        }

        List<Hardware> hardwares = hardwareRepository.findBySerialNumberIn(updateRequest.hardwareSerialNumber());
        Set<String> foundSerials = hardwares.stream().map(Hardware::getSerialNumber).collect(Collectors.toSet());

        StringBuilder notFoundSerials = new StringBuilder();
        updateRequest.hardwareSerialNumber().stream()
                .filter(serial -> !foundSerials.contains(serial))
                .forEach(serial -> notFoundSerials.append("- ").append(serial).append("\n"));

        if (!notFoundSerials.isEmpty()) {
            log.warn("Serial numbers not found during update: {}", notFoundSerials.toString());
            throw new HardwareNotFoundException("The Serial Numbers were not found:\n" + notFoundSerials);
        }

        hardwareMovement.setEmployee(employee);
        hardwareMovement.setHardware(hardwares);
        hardwareMovement.setType(updateRequest.type());
        hardwareMovement.setObservation(updateRequest.observation());
        hardwareMovement.setDateTimeRequest(LocalDate.now());

        hardwareMovementRepository.save(hardwareMovement);
        log.info("Hardware movement updated successfully, ID: {}", hardwareMovement.getId());

        return HardwareMovementMapper.toResponseDTO(hardwareMovement);
    }
}