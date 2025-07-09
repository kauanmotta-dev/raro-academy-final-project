package br.com.raroacademy.rarohardwares.service.hardwareregistration;

import br.com.raroacademy.rarohardwares.domain.employee.entity.Employee;
import br.com.raroacademy.rarohardwares.domain.hardware.entity.Hardware;
import br.com.raroacademy.rarohardwares.domain.hardwareregistration.dto.HardwareRegistrationRequestDTO;
import br.com.raroacademy.rarohardwares.domain.hardwareregistration.dto.HardwareRegistrationResponseDTO;
import br.com.raroacademy.rarohardwares.domain.hardwareregistration.identity.HardwareRegistration;
import br.com.raroacademy.rarohardwares.repository.employee.EmployeeRepository;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareRepository;
import br.com.raroacademy.rarohardwares.repository.hardwareregistration.HardwareRegistrationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HardwareRegistrationService {

    private final HardwareRegistrationRepository hardwareRegistrationRepository;
    private final HardwareRepository hardwareRepository;
    private final EmployeeRepository employeeRepository;

    public HardwareRegistrationResponseDTO registerHardwareMovement (HardwareRegistrationRequestDTO dto){

        List<Hardware> hardwares = hardwareRepository.findBySerialNumber(dto.hardwareSerialNumber());

        Employee employee = employeeRepository.findByCPF(dto.employeeCFP());

        HardwareRegistration registration = new HardwareRegistration();
        registration.setEmployee(employee);
        registration.setHardware(hardwares);
        registration.setHardwareMovement(dto.hardwareMovement());
        registration.setObservation(dto.observation());

        hardwareRegistrationRepository.save(registration);

        return new HardwareRegistrationResponseDTO(
                registration.getId(),
                employee.getName(),
                dto.hardwareSerialNumber(),
                dto.hardwareMovement(),
                dto.hardwareShipping(),
                null,
                null,
                dto.observation()
                );
    }

    public List<HardwareRegistrationResponseDTO> listAllRegistration(){
        return hardwareRegistrationRepository.findAll().stream()
                .map(register -> new HardwareRegistrationResponseDTO(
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