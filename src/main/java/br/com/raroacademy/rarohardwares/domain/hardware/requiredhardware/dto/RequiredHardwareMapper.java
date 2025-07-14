package br.com.raroacademy.rarohardwares.domain.hardware.requiredhardware.dto;

import br.com.raroacademy.rarohardwares.domain.employee.entity.Employee;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.entity.HardwareTypes;
import br.com.raroacademy.rarohardwares.domain.hardware.requiredhardware.entity.RequiredHardware;
import br.com.raroacademy.rarohardwares.repository.employee.EmployeeRepository;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareTypesRepository;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;

public class RequiredHardwareMapper {
    @Autowired
    static EmployeeRepository employeeRepository;
    @Autowired
    static HardwareTypesRepository hardwareTypesRepository;

    public static RequiredHardware requestDTOToRequiredHardware(RequiredHardwareRequestDTO dto) {
        RequiredHardware entity = new RequiredHardware();
        Optional<Employee> employee = employeeRepository.findById(String.valueOf(dto.idEmployee())); // MUDAR QUANDO O ID DO EMPLOYEE FOR UM LONG
        if (employee.isEmpty()) {
            throw new RuntimeException("The informed Employee ID does not exist");
        }
        entity.setIdEmployee(employee.get());
        Optional<HardwareTypes> hardwareType = hardwareTypesRepository.findById(dto.idType());
        if (hardwareType.isEmpty()) {
            throw new RuntimeException("The informed Hardware Type ID does not exist");
        }
        entity.setIdHardwareTypes(hardwareType.get());
        entity.setQuantityNeeded(dto.quantityNeeded());
        return entity;
    }

    public static RequiredHardwareResponseDTO requiredHardwareToResponseDTO(RequiredHardware requiredHardware) {
        return new RequiredHardwareResponseDTO(requiredHardware.getIdRequiredHardware()
                , requiredHardware.getIdEmployee().getCpf() // MUDAR QUANDO O ID DO EMPLOYEE FOR UM LONG
                , requiredHardware.getIdHardwareTypes().getIdType()
                , requiredHardware.getQuantityNeeded());
    }
}
