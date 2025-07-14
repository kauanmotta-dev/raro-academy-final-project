package br.com.raroacademy.rarohardwares.service.hardware;

import br.com.raroacademy.rarohardwares.domain.employee.entity.Employee;
import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.Hardware;
import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.HardwareStatus;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaremovement.dto.HardwareMovementRequestDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaremovement.dto.HardwareMovementResponseDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaremovement.entity.HardwareMovement;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwareshipment.dto.HardwareShipmentRequestDTO;
import br.com.raroacademy.rarohardwares.exception.hardware.EmployeeNotFoundException;
import br.com.raroacademy.rarohardwares.exception.hardware.HardwareMovementNotFoundException;
import br.com.raroacademy.rarohardwares.exception.hardware.HardwareValidationException;
import br.com.raroacademy.rarohardwares.repository.employee.EmployeeRepository;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareRepository;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareMovementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HardwareMovementService {


//    .
//    .
//    Tempo De Uso
//    .
//    .


    private final EmployeeRepository employeeRepository;
    private final HardwareRepository hardwareRepository;
    private final HardwareMovementRepository hardwareMovementRepository;
    private final HardwareShipmentService hardwareShipmentService;

    public HardwareMovementResponseDTO registerHardwareMoviment(HardwareMovementRequestDTO dto) {

        Employee employee = employeeRepository.findByCpf(dto.employeeCPF())
                .orElseThrow(() -> new EmployeeNotFoundException("Employee not found!"));

        List<Hardware> hardwares = hardwareRepository.findBySerialNumber(dto.hardwareSerialNumber());

        StringBuilder hardwareNotFound = new StringBuilder();
        StringBuilder hardwareUnavailable = new StringBuilder();

        Set<String> serialFound = hardwares.stream()
                .map(Hardware::getSerialNumber)
                .collect(Collectors.toSet());

        dto.hardwareSerialNumber().stream()
                .filter(serial -> !serialFound.contains(serial))
                .forEach(serial -> hardwareNotFound.append("- " + serial + " not found!\n"));


        hardwares.stream().filter(hardware -> hardware.getStatus() != HardwareStatus.AVAILABLE)
                .forEach(hardware -> hardwareUnavailable.append("- " + hardware.getSerialNumber() + " is unavailable!\n"));


        StringBuilder error = new StringBuilder("Errors in hardware validation:\n");

        if (hardwareNotFound.length() > 0) {
            error.append("\nHardwares not found:\n").append(hardwareNotFound);
        }

        if (hardwareUnavailable.length() > 0) {
            error.append("\nHardwares unavaliable:\n").append(hardwareUnavailable);
        }

        boolean errorFound = (hardwareNotFound.length() > 0 || hardwareUnavailable.length() > 0);

        if (errorFound) {
            throw new HardwareValidationException(error.toString());
        }

        HardwareMovement hardwareMovement = new HardwareMovement();
        hardwareMovement.setHardware(hardwares);
        hardwareMovement.setEmployee(employee);
        hardwareMovement.setType(dto.type());
        hardwareMovement.setDateTimeRequest(LocalDateTime.now());
        hardwareMovement.setObservation(dto.observation());

        hardwareMovementRepository.save(hardwareMovement);

        HardwareShipmentRequestDTO shipmentDTO = new HardwareShipmentRequestDTO(
                dto.hardwareSerialNumber(),
                dto.employeeCPF(),
                hardwareMovement.getId(),
                null,
                null,
                null,
                dto.observation()
        );

        hardwareShipmentService.registerHardwareMovement(shipmentDTO);

        return new HardwareMovementResponseDTO(
                hardwareMovement.getId(),
                employee.getName(),
                dto.hardwareSerialNumber(),
                hardwareMovement.getType(),
                hardwareMovement.getDateTimeRequest(),
                hardwareMovement.getObservation()
        );
    }

    public HardwareMovementResponseDTO findByHardwareMovementId(Long id) {

        HardwareMovement hardwareMovement = hardwareMovementRepository.findById(id)
                .orElseThrow(() -> new HardwareMovementNotFoundException("HardwareMovement not found!"));

        HardwareMovementResponseDTO response = new HardwareMovementResponseDTO(
                hardwareMovement.getId(),
                hardwareMovement.getEmployee().getName(),
                hardwareMovement.getHardware().stream().map(Hardware::getSerialNumber).toList(),
                hardwareMovement.getType(),
                hardwareMovement.getDateTimeRequest(),
                hardwareMovement.getObservation()
        );

        return response;
    }

    public List<HardwareMovementResponseDTO> findHardwareMovementByEmployeeCPF(String employeeCPF) {

        List<HardwareMovement> hardwareMovementList = hardwareMovementRepository.findByCPF(employeeCPF);

        if (hardwareMovementList.isEmpty()) {
            throw new EmployeeNotFoundException("This CPF has no HardwareMovement!");
        }

        return hardwareMovementList.stream()
                .map(hardwareMovement -> new HardwareMovementResponseDTO(
                        hardwareMovement.getId(),
                        hardwareMovement.getEmployee().getName(),
                        hardwareMovement.getHardware().stream().map(Hardware::getSerialNumber).toList(),
                        hardwareMovement.getType(),
                        hardwareMovement.getDateTimeRequest(),
                        hardwareMovement.getObservation()
                )).toList();
    }

    public List<HardwareMovementResponseDTO> findAllHardwareMovement() {

        List<HardwareMovement> hardwareMovementList = hardwareMovementRepository.findAll();

        if (hardwareMovementList.isEmpty()) {
            throw new HardwareMovementNotFoundException("There is not Hardware Movement!");
        }

        return hardwareMovementList.stream()
                .map(hardwareMovement -> new HardwareMovementResponseDTO(
                        hardwareMovement.getId(),
                        hardwareMovement.getEmployee().getName(),
                        hardwareMovement.getHardware().stream().map(Hardware::getSerialNumber).toList(),
                        hardwareMovement.getType(),
                        hardwareMovement.getDateTimeRequest(),
                        hardwareMovement.getObservation()
                )).toList();
    }

    public HardwareMovementResponseDTO updateHardwareMovement(Long HardwareMovementid, HardwareMovementRequestDTO updateRequest) {

        HardwareMovement hardwareMovement = hardwareMovementRepository.findById(HardwareMovementid)
                .orElseThrow(() -> new HardwareMovementNotFoundException("HardwareMovement with ID " + HardwareMovementid + " not found!"));

        Employee employee = employeeRepository.findByCpf(updateRequest.employeeCPF())
                .orElseThrow(() -> new EmployeeNotFoundException("Employee with CPF " + updateRequest.employeeCPF() + " not found!"));

        List<Hardware> hardwares = hardwareRepository.findBySerialNumber(updateRequest.hardwareSerialNumber());
        Set<String> foundSerials = hardwares.stream().map(Hardware::getSerialNumber).collect(Collectors.toSet());

        StringBuilder notFoundSerials = new StringBuilder();
        updateRequest.hardwareSerialNumber().stream()
                .filter(serial -> !foundSerials.contains(serial))
                .forEach(serial -> notFoundSerials.append("- " + serial + "\n"));

        if (notFoundSerials.length() > 0) {
            throw new HardwaresNotFoundException("The Serial Numbers were not found:\n" + notFoundSerials);
        }

        hardwareMovement.setEmployee(employee);
        hardwareMovement.setHardware(hardwares);
        hardwareMovement.setType(updateRequest.type());
        hardwareMovement.setObservation(updateRequest.observation());
        hardwareMovement.setDateTimeRequest(LocalDateTime.now());

        hardwareMovementRepository.save(hardwareMovement);

        return new HardwareMovementResponseDTO(
                hardwareMovement.getId(),
                employee.getName(),
                hardwares.stream().map(Hardware::getSerialNumber).toList(),
                hardwareMovement.getType(),
                hardwareMovement.getDateTimeRequest(),
                hardwareMovement.getObservation()
        );
    }

    public void cancelHardwareMovement(Long hardwareMovementId){

        HardwareMovement hardwareMovement = hardwareMovementRepository.findById(hardwareMovementId)
                .orElseThrow(() -> new HardwareMovementNotFoundException("The Hardware Movement not found!"));


//        .
//        .
//        NÃO FAZ NADA
//        .
//        .


    }
}