package br.com.raroacademy.rarohardwares.service.employee;

import br.com.raroacademy.rarohardwares.domain.address.dto.AddressRequestDTO;
import br.com.raroacademy.rarohardwares.domain.address.dto.ViaCepResponseDTO;
import br.com.raroacademy.rarohardwares.domain.address.entity.Address;
import br.com.raroacademy.rarohardwares.domain.address.dto.AddressResponseDTO;
import br.com.raroacademy.rarohardwares.domain.address.mapper.AddressMapper;
import br.com.raroacademy.rarohardwares.domain.employee.dto.*;
import br.com.raroacademy.rarohardwares.domain.employee.entity.Employee;
import br.com.raroacademy.rarohardwares.domain.employee.mapper.EmployeeMapper;
import br.com.raroacademy.rarohardwares.exceptions.employee.*;
import br.com.raroacademy.rarohardwares.repository.employee.EmployeeRepository;
import br.com.raroacademy.rarohardwares.service.address.AddressService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final AddressService addressService;
    private final EmployeeMapper employeeMapper;
    private final AddressMapper addressMapper;


    private Employee createEmployeeFromDTO(EmployeeRequestDTO dto, Address address) {
        Employee employee = new Employee();
        employee.setCpf(dto.cpf());
        employee.setName(dto.name());
        employee.setPhoneNumber(dto.phoneNumber());
        employee.setContractStart(dto.contractStart());
        address.setEmployee(employee);
        employee.setAddresses(List.of(address));
        return employee;
    }

    private Address createAddressFromDTOAndViaCep(EmployeeRequestDTO dto, AddressResponseDTO viaCep) {
        Address address = new Address();
        address.setZipCode(dto.zipCode());
        address.setStreet(viaCep.street());
        address.setDistrict(viaCep.district());
        address.setUf(viaCep.uf());
        address.setCity(viaCep.city());
        address.setState(viaCep.state());
        address.setRegion(viaCep.region());
        address.setComplement(dto.complement());
        address.setUnit(dto.unit());
        return address;
    }

    public EmployeeResponseDTO createEmployee(EmployeeRequestDTO dto) {
        log.info("Starting creation of new employee with CPF {}", dto.cpf());
        employeeRepository.findByCpf(dto.cpf()).ifPresent(e -> {
            log.warn("Employee with CPF {} already exists", dto.cpf());
            throw new EmployeeAlreadyExistsException("There is already an employee with the CPF: " + dto.cpf());
        });

        ViaCepResponseDTO viaCep = addressService.findByCep(dto.zipCode());
        AddressResponseDTO addressDTO = addressMapper.toAddressResponseDTO(viaCep);
        Address address = createAddressFromDTOAndViaCep(dto, addressDTO);
        Employee employee = createEmployeeFromDTO(dto, address);

        Employee saved = employeeRepository.save(employee);
        log.info("Employee with CPF {} successfully created", dto.cpf());
        return employeeMapper.toResponseDTO(saved);
    }

    public List<EmployeeResponseDTO> getEmployees(){
        log.info("Fetching all employees");
        List<EmployeeResponseDTO> list = employeeRepository.findAll().stream().map(employeeMapper::toResponseDTO).toList();
        log.info("Found {} employees", list.size());
        return list;
    }

    public EmployeeResponseDTO getEmployeeById(Long id) {
        log.info("Fetching employee by ID {}", id);
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Employee with ID {} not found", id); return new EmployeeNotFoundException("Employee with ID " + id + " not found.");
                });
        log.info("Employee with ID {} successfully found", id);
        return employeeMapper.toResponseDTO(employee);
    }

    public List<EmployeeResponseDTO> getEmployeeByName(String name) {
        log.info("Fetching employees with name containing '{}'", name);
        List<Employee> employee = employeeRepository.findByNameContaining(name);
        if (employee.isEmpty()){
            log.warn("No employee found with name: {}", name);
            throw new EmployeeNotFoundException("No employee found with name: " + name);
        }
        log.info("Found {} employee(s) with name containing '{}'", employee.size(), name);
        return employee.stream().map(employeeMapper::toResponseDTO).toList();
    }

    public EmployeeResponseDTO updateEmployeeById(Long id, EmployeeUpdateRequestDTO dto) {
        log.info("Updating employee with ID {}", id);
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Employee with ID {} not found", id);
                    return new EmployeeNotFoundException("Employee with ID " + id + " not found.");
                });

        employee.setName(dto.name());
        employee.setPhoneNumber(dto.phoneNumber());

        ViaCepResponseDTO viaCep = addressService.findByCep(dto.zipCode());
        AddressResponseDTO addressDTO = addressMapper.toAddressResponseDTO(viaCep);
        AddressRequestDTO addressRequest = new AddressRequestDTO(
                dto.zipCode(),
                dto.unit(),
                dto.complement()
        );
        Address updatedAddress = addressMapper.toEntity(addressDTO, addressRequest);
        updatedAddress.setEmployee(employee);

        employee.getAddresses().clear();
        employee.getAddresses().add(updatedAddress);

        Employee updated = employeeRepository.save(employee);
        log.info("Employee with ID {} successfully updated", id);
        return employeeMapper.toResponseDTO(updated);
    }

    public EmployeeResponseDTO reactivateEmployeeId(Long id, EmployeReactivateDTO dto) {
        log.info("Reactivating employee with ID {}", id);
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Employee with ID {} not found", id);
                    return new EmployeeNotFoundException("Employee with ID " + id + " not found.");
                });

        LocalDate startContract = dto.contractStart();

        if (startContract == null) {
            log.warn("Reactivation date is null for employee ID {}", id);
            throw new InvalidContractDateException("Contract start date must be provided.");
        } else if (!employee.isInactive()) {
            log.warn("Employee with ID {} is already active", id);
            throw new EmployeeReactivationException("Employee is already active and cannot be reactivated.");
        }else if (startContract.isBefore(employee.getContractStart())) {
            log.warn("Invalid reactivation date for employee ID {}", id);
            throw new InvalidContractDateException(
                    "Reactivation date must be after previous contract start date: " + employee.getContractStart()
            );
        } else if (startContract.isBefore(LocalDate.now())) {
            log.warn("Reactivation date is in the past for employee ID {}", id);
            throw new InvalidContractDateException("Reactivation date must be today or in the future.");
        }

        employee.setContractStart(startContract);
        employee.setContractTermination(null);

        log.info("Employee with ID {} successfully reactivated", id);
        return employeeMapper.toResponseDTO(employeeRepository.save(employee));
    }

    public EmployeeResponseDTO inactiveEmployeeId(Long id, EmployeInactivateDTO dto) {
        log.info("Inactivating employee with ID {}", id);
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Employee with ID {} not found", id);
                    return new EmployeeNotFoundException("Employee with ID " + id + " not found.");
                });

        LocalDate terminationDate = dto.contractTermination();

        if (terminationDate == null) {
            log.warn("Termination date is null for employee ID {}", id);
            throw new InvalidContractDateException("Contract termination date must be provided.");
        } else if (terminationDate.isBefore(employee.getContractStart())) {
            log.warn("Invalid termination date for employee ID {}", id);
            throw new InvalidContractDateException("Contract termination date must be after the contract start date.");
        }

        employee.setContractTermination(terminationDate);
        log.info("Employee with ID {} successfully inactivated", id);
        return employeeMapper.toResponseDTO(employeeRepository.save(employee));

    }

    public String deleteEmployeeId(Long id) {
        log.info("Deleting employee with ID {}", id);
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Employee with ID {} not found", id);
                    return new EmployeeNotFoundException("Employee with ID " + id + " not found.");
                });

        try {
            employeeRepository.delete(employee);
        } catch (DataIntegrityViolationException ex) {
            log.warn("Failed to delete employee with ID {} due to related records", id);
            throw new EmployeeDeletionException("Cannot delete employee with ID " + id + " because there are related records.");
        }
        log.info("Employee with ID {} successfully deleted", id);
        return "Employee has been deleted";
    }
}