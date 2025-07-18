package br.com.raroacademy.rarohardwares.domain.hardware.requiredhardware.dto;

import br.com.raroacademy.rarohardwares.domain.employee.entity.Employee;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.entity.HardwareTypes;
import br.com.raroacademy.rarohardwares.domain.hardware.requiredhardware.entity.RequiredHardware;
import br.com.raroacademy.rarohardwares.exceptions.employee.EmployeeNotFoundException;
import br.com.raroacademy.rarohardwares.exceptions.hardware.HardwareTypeNotFoundException;
import br.com.raroacademy.rarohardwares.repository.employee.EmployeeRepository;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareTypesRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;


@Component
@RequiredArgsConstructor
public class RequiredHardwareMapper {

    private final EmployeeRepository employeeRepository;
    private final HardwareTypesRepository hardwareTypesRepository;

    public RequiredHardware requestDTOToRequiredHardware(RequiredHardwareRequestDTO dto) {
        RequiredHardware entity = new RequiredHardware();
        Optional<Employee> employee = employeeRepository.findById(dto.idEmployee());
        if (employee.isEmpty()) {
            throw new EmployeeNotFoundException("The informed Employee ID does not exist");
        }
        entity.setIdEmployee(employee.get());
        Optional<HardwareTypes> hardwareType = hardwareTypesRepository.findById(dto.idType());
        if (hardwareType.isEmpty()) {
            throw new HardwareTypeNotFoundException("The informed Hardware Type ID does not exist");
        }
        entity.setIdHardwareTypes(hardwareType.get());
        entity.setQuantityNeeded(dto.quantityNeeded());
        return entity;
    }

    public RequiredHardwareResponseDTO requiredHardwareToResponseDTO(RequiredHardware requiredHardware) {
        return new RequiredHardwareResponseDTO(requiredHardware.getIdRequiredHardware()
                , requiredHardware.getIdEmployee().getId()
                , requiredHardware.getIdHardwareTypes().getIdType()
                , requiredHardware.getQuantityNeeded());
    }
}
