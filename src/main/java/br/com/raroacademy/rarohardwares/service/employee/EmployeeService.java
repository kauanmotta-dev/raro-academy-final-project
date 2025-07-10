package br.com.raroacademy.rarohardwares.service.employee;

import br.com.raroacademy.rarohardwares.domain.address.dto.AddressRequestDTO;
import br.com.raroacademy.rarohardwares.domain.address.entity.Address;
import br.com.raroacademy.rarohardwares.domain.address.dto.AddressResponseDTO;
import br.com.raroacademy.rarohardwares.domain.address.mapper.AddressMapper;
import br.com.raroacademy.rarohardwares.domain.employee.dto.EmployeContractDTO;
import br.com.raroacademy.rarohardwares.domain.employee.dto.EmployeeResponseDTO;
import br.com.raroacademy.rarohardwares.domain.employee.dto.EmployeeRequestDTO;
import br.com.raroacademy.rarohardwares.domain.employee.dto.EmployeeUpdateRequestDTO;
import br.com.raroacademy.rarohardwares.domain.employee.entity.Employee;
import br.com.raroacademy.rarohardwares.domain.employee.mapper.EmployeeMapper;
import br.com.raroacademy.rarohardwares.exceptions.address.InvalidZipCodeException;
import br.com.raroacademy.rarohardwares.exceptions.employee.EmployeeAlreadyExistsException;
import br.com.raroacademy.rarohardwares.exceptions.employee.InvalidContractTerminationDateException;
import br.com.raroacademy.rarohardwares.exceptions.employee.EmployeeNotFoundException;
import br.com.raroacademy.rarohardwares.repository.employee.EmployeeRepository;
import br.com.raroacademy.rarohardwares.service.address.AddressService;
import feign.FeignException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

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
        employee.setRequiredHardware(dto.requiredHardware());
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
        employeeRepository.findByCpf(dto.cpf()).ifPresent(e -> {
            throw new EmployeeAlreadyExistsException("There is already an employee with the CPF: " + dto.cpf());
        });

        AddressResponseDTO viaCep;
        try {
            viaCep = addressService.findByCep(dto.zipCode());
        } catch (FeignException.NotFound e) {
            throw new InvalidZipCodeException("ZIP code not found: " + dto.zipCode());
        }

        Address address = createAddressFromDTOAndViaCep(dto, viaCep);
        Employee employee = createEmployeeFromDTO(dto, address);

        Employee saved = employeeRepository.save(employee);
        return employeeMapper.toResponseDTO(saved);
    }

    public List<EmployeeResponseDTO> getEmployees(){
        return employeeRepository.findAll().stream().map(employeeMapper::toResponseDTO).toList();
    }

    public EmployeeResponseDTO getEmployeeByCPF(String cpf) {
        Employee employee = employeeRepository.findByCpf(cpf)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee with CPF: " + cpf + " not found."));
        return employeeMapper.toResponseDTO(employee);
    }

    public EmployeeResponseDTO updateEmployee(String cpf, EmployeeUpdateRequestDTO dto) {
        Employee employee = employeeRepository.findByCpf(cpf)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee with : " + cpf + " not found."));

        if (dto.name() != null) employee.setName(dto.name());
        if (dto.phoneNumber() != null) employee.setPhoneNumber(dto.phoneNumber());

        if (dto.zipCode() != null) {
            AddressResponseDTO viaCep;
            try {
                viaCep = addressService.findByCep(dto.zipCode());
            } catch (Exception e) {
                throw new InvalidZipCodeException("CEP " + dto.zipCode() + " invalid or not found.");
            }

            AddressRequestDTO addressRequest = new AddressRequestDTO(
                    dto.zipCode(),
                    dto.unit(),
                    dto.complement()
            );

            Address updatedAddress = addressMapper.toEntity(viaCep, addressRequest);
            updatedAddress.setEmployee(employee);

            employee.getAddresses().clear();
            employee.getAddresses().add(updatedAddress);
        }

        Employee updated = employeeRepository.save(employee);
        return employeeMapper.toResponseDTO(updated);
    }

    public EmployeeResponseDTO inactiveEmployee(String cpf, EmployeContractDTO dto) {
        Employee employee = employeeRepository.findByCpf(cpf)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee with CPF " + cpf + " not found."));

        if (dto.contractTermination() == null) {
            throw new InvalidContractTerminationDateException("Contract termination date must be provided.");
        }

        if (dto.contractTermination().isBefore(employee.getContractStart())) {
            throw new InvalidContractTerminationDateException("Contract end date must be after the start date.");
        }

        employee.setContractTermination(dto.contractTermination());
        return employeeMapper.toResponseDTO(employeeRepository.save(employee));
    }

    public void deleteEmployee(String cpf) {
        Employee employee = employeeRepository.findByCpf(cpf)
                        .orElseThrow(() -> new EmployeeNotFoundException("Employee with CPF " + cpf + " not found."));

        employeeRepository.delete(employee);
    }

    @Scheduled(cron = "0 0 0 * * MON")
    @Transactional
    public void deleteInactiveEmployeesOlderThanTwoYears() {
        LocalDate twoYearsAgo = LocalDate.now().minusYears(2);
        employeeRepository.deleteAllInactiveBefore(twoYearsAgo);
    }
}