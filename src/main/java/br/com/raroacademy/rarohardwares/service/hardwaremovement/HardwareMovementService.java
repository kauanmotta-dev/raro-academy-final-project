package br.com.raroacademy.rarohardwares.service.hardwaremovement;

import br.com.raroacademy.rarohardwares.domain.employee.entity.Employee;
import br.com.raroacademy.rarohardwares.domain.hardware.entity.Hardware;
import br.com.raroacademy.rarohardwares.domain.hardwaremovement.dto.HardwareMovementRequestDTO;
import br.com.raroacademy.rarohardwares.domain.hardwaremovement.dto.HardwareMovementResponseDTO;
import br.com.raroacademy.rarohardwares.domain.hardwaremovement.entity.HardwareMovement;
import br.com.raroacademy.rarohardwares.repository.employee.EmployeeRepository;
import br.com.raroacademy.rarohardwares.repository.hardwaremovement.HardwareMovementRepository;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareRepository;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class HardwareMovementService {

    private final EmployeeRepository employeeRepository;
    private final HardwareRepository hardwareRepository;
    private final HardwareMovementRepository hardwareMovementRepository;

    public HardwareMovementResponseDTO registerHardwareMoviment (HardwareMovementRequestDTO dto) {

        Employee employee = employeeRepository.findById(dto.employeeCPF())
                .orElseThrow(() -> new RuntimeException("Employee not found!"));

        Hardware hardware = hardwareRepository.findById(dto.hardwareSerialNumber())
                .orElseThrow(() -> new RuntimeException("Hardware not found!"));

        if(hardware.getAvailable() == false) {
            throw new IllegalStateException("Hardware not available!");
        }

        if(hardware.getDamaged() == false) {
            throw new IllegalStateException("Hardware is damaged!");
        }

        HardwareMovement hardwareMovement = new HardwareMovement();
        hardwareMovement.setHardware(hardware);
        hardwareMovement.setEmployee(employee);
        hardwareMovement.setType(dto.type());
        hardwareMovement.setDateTime(LocalDateTime.now());
        hardwareMovement.setObservation(dto.observation());

        hardwareMovementRepository.save(hardwareMovement);

        return new HardwareMovementResponseDTO (
                hardwareMovement.getId(),
                employee.getName(),
                hardware.getSerialNumber(),
                hardwareMovement.getType(),
                hardwareMovement.getDateTime(),
                hardwareMovement.getObservation()
        );
    }
}
