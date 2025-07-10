package br.com.raroacademy.rarohardwares.service.hardwaremovement;

import br.com.raroacademy.rarohardwares.domain.employee.entity.Employee;
import br.com.raroacademy.rarohardwares.domain.hardware.entity.Hardware;
import br.com.raroacademy.rarohardwares.domain.hardwaremovement.dto.HardwareMovementRequestDTO;
import br.com.raroacademy.rarohardwares.domain.hardwaremovement.dto.HardwareMovementResponseDTO;
import br.com.raroacademy.rarohardwares.domain.hardwaremovement.entity.HardwareMovement;
import br.com.raroacademy.rarohardwares.domain.hardwaremovement.entity.TypeMovement;
import br.com.raroacademy.rarohardwares.domain.hardwareregistration.dto.HardwareRegistrationRequestDTO;
import br.com.raroacademy.rarohardwares.repository.employee.EmployeeRepository;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareRepository;
import br.com.raroacademy.rarohardwares.repository.hardwaremovement.HardwareMovementRepository;
import br.com.raroacademy.rarohardwares.service.hardwareregistration.HardwareRegistrationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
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
    private final HardwareRegistrationService hardwareRegistrationService;

    public HardwareMovementResponseDTO registerHardwareMoviment(HardwareMovementRequestDTO dto) {

        Employee employee = employeeRepository.findById(dto.employeeCPF())
                .orElseThrow(() -> new IllegalArgumentException("Employee not found!"));

        List<Hardware> hardwares = hardwareRepository.findBySerialNumber(dto.hardwareSerialNumber());

        StringBuilder hardwareNotFound = new StringBuilder();
        StringBuilder hardwareUnavailable = new StringBuilder();
        StringBuilder hardwareDamaged = new StringBuilder();

        Set<String> serialFound = hardwares.stream()
                .map(Hardware::getSerialNumber)
                .collect(Collectors.toSet());

        dto.hardwareSerialNumber().stream()
                .filter(serial -> !serialFound.contains(serial))
                .forEach(serial -> hardwareNotFound.append("- " + serial + "\n"));


        hardwares.stream().filter(hardware -> !hardware.getAvailable())
                .forEach(hardware -> hardwareUnavailable.append("- " + hardware.getSerialNumber() + "\n"));

        hardwares.stream().filter(Hardware::getDamaged)
                .forEach(hardware -> hardwareDamaged.append("- " + hardware.getSerialNumber() + "\n"));

        StringBuilder error = new StringBuilder("Errors in hardwares validation:\n");

        if (hardwareNotFound.length() > 0) {
            error.append("\nHardwares not found:\n").append(hardwareNotFound);
        }

        if (hardwareUnavailable.length() > 0) {
            error.append("\nHardwares unavaliable:\n").append(hardwareUnavailable);
        }

        if (hardwareDamaged.length() > 0) {
            error.append("\nHardwares damaged:\n").append(hardwareDamaged);
        }

        boolean errorFound = (hardwareNotFound.length() > 0 || hardwareUnavailable.length() > 0 || hardwareDamaged.length() > 0);

        if (errorFound) {
            throw new IllegalStateException(error.toString());
        }

        HardwareMovement hardwareMovement = new HardwareMovement();
        hardwareMovement.setHardware(hardwares);
        hardwareMovement.setEmployee(employee);
        hardwareMovement.setType(dto.type());
        hardwareMovement.setDateTime(LocalDateTime.now());
        hardwareMovement.setObservation(dto.observation());

        hardwareMovementRepository.save(hardwareMovement);

        HardwareRegistrationRequestDTO registrationDTO = new HardwareRegistrationRequestDTO(
                dto.hardwareSerialNumber(),
                dto.employeeCPF(),
                hardwareMovement,
                LocalDate.now(),
                null,
                null,
                dto.observation()
        );

        hardwareRegistrationService.registerHardwareMovement(registrationDTO);

        return new HardwareMovementResponseDTO(
                hardwareMovement.getId(),
                employee.getName(),
                dto.hardwareSerialNumber(),
                hardwareMovement.getType(),
                hardwareMovement.getDateTime(),
                hardwareMovement.getObservation()
        );
    }

    public HardwareMovementResponseDTO findByHardwareMovementId(Long id) {

        HardwareMovement hardwareMovement = hardwareMovementRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("HardwareMovement not found!"));

        HardwareMovementResponseDTO response = new HardwareMovementResponseDTO(
                hardwareMovement.getId(),
                hardwareMovement.getEmployee().getName(),
                hardwareMovement.getHardware().stream().map(Hardware::getSerialNumber).toList(),
                hardwareMovement.getType(),
                hardwareMovement.getDateTime(),
                hardwareMovement.getObservation()
        );

        return response;
    }

    public List<HardwareMovementResponseDTO> findHardwareMovementByEmployeeCPF(String employeeCPF) {

        List<HardwareMovement> hardwareMovementList = hardwareMovementRepository.findByCPF(employeeCPF);

        if (hardwareMovementList.isEmpty()) {
            throw new IllegalStateException("This CPF has no HardwareMovement!");
        }

        return hardwareMovementList.stream()
                .map(hardwareMovement -> new HardwareMovementResponseDTO(
                        hardwareMovement.getId(),
                        hardwareMovement.getEmployee().getName(),
                        hardwareMovement.getHardware().stream().map(Hardware::getSerialNumber).toList(),
                        hardwareMovement.getType(),
                        hardwareMovement.getDateTime(),
                        hardwareMovement.getObservation()
                )).toList();
    }

    public List<HardwareMovementResponseDTO> findAllHardwareMovement() {

        List<HardwareMovement> hardwareMovementList = hardwareMovementRepository.findAll();

        if (hardwareMovementList.isEmpty()) {
            throw new IllegalStateException("There is not Hardware Movement!");
        }

        return hardwareMovementList.stream()
                .map(hardwareMovement -> new HardwareMovementResponseDTO(
                        hardwareMovement.getId(),
                        hardwareMovement.getEmployee().getName(),
                        hardwareMovement.getHardware().stream().map(Hardware::getSerialNumber).toList(),
                        hardwareMovement.getType(),
                        hardwareMovement.getDateTime(),
                        hardwareMovement.getObservation()
                )).toList();
    }

    public HardwareMovementResponseDTO updateHardwareMovement(Long HardwareMovementid, HardwareMovementRequestDTO updateRequest) {

        HardwareMovement hardwareMovement = hardwareMovementRepository.findById(HardwareMovementid)
                .orElseThrow(() -> new IllegalArgumentException("HardwareMovement with ID " + HardwareMovementid + " not found!"));

        Employee employee = employeeRepository.findById(updateRequest.employeeCPF())
                .orElseThrow(() -> new IllegalArgumentException("Employee with CPF " + updateRequest.employeeCPF() + " not found!"));

        List<Hardware> hardwares = hardwareRepository.findBySerialNumber(updateRequest.hardwareSerialNumber());
        Set<String> foundSerials = hardwares.stream().map(Hardware::getSerialNumber).collect(Collectors.toSet());

        StringBuilder notFoundSerials = new StringBuilder();
        updateRequest.hardwareSerialNumber().stream()
                .filter(serial -> !foundSerials.contains(serial))
                .forEach(serial -> notFoundSerials.append("- " + serial + "\n"));

        if (notFoundSerials.length() > 0) {
            throw new IllegalArgumentException("The Serial Numbers were not found:\n" + notFoundSerials);
        }

        hardwareMovement.setEmployee(employee);
        hardwareMovement.setHardware(hardwares);
        hardwareMovement.setType(updateRequest.type());
        hardwareMovement.setObservation(updateRequest.observation());
        hardwareMovement.setDateTime(LocalDateTime.now());

        hardwareMovementRepository.save(hardwareMovement);

        return new HardwareMovementResponseDTO(
                hardwareMovement.getId(),
                employee.getName(),
                hardwares.stream().map(Hardware::getSerialNumber).toList(),
                hardwareMovement.getType(),
                hardwareMovement.getDateTime(),
                hardwareMovement.getObservation()
        );
    }

    public void cancelHardwareMovement(Long hardwareMovementId){

        HardwareMovement hardwareMovement = hardwareMovementRepository.findById(hardwareMovementId)
                .orElseThrow(() -> new IllegalArgumentException("The Hardware Movement not found!"));


//        .
//        .
//        NÃO FAZ NADA
//        .
//        .


    }
}