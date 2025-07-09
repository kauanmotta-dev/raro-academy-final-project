package br.com.raroacademy.rarohardwares.service.employee;

import br.com.raroacademy.rarohardwares.domain.address.dto.AddressRequestDTO;
import br.com.raroacademy.rarohardwares.domain.address.entity.Address;
import br.com.raroacademy.rarohardwares.domain.address.dto.AddressResponseDTO;
import br.com.raroacademy.rarohardwares.domain.employee.dto.EmployeeResponseDTO;
import br.com.raroacademy.rarohardwares.domain.employee.dto.EmployeeRequestDTO;
import br.com.raroacademy.rarohardwares.domain.employee.dto.EmployeeUpdateRequestDTO;
import br.com.raroacademy.rarohardwares.domain.employee.entity.Employee;
import br.com.raroacademy.rarohardwares.repository.employee.EmployeeRepository;
import br.com.raroacademy.rarohardwares.service.address.AddressService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final AddressService addressService;

    public EmployeeResponseDTO createEmployee(EmployeeRequestDTO dto) {
        AddressResponseDTO viaCep = addressService.findByCep(dto.zipCode());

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

        Employee employee = new Employee();
        employee.setCpf(dto.cpf());
        employee.setName(dto.name());
        employee.setRequiredHardware(dto.requiredHardware());
        employee.setPhoneNumber(dto.phoneNumber());
        employee.setContractStart(LocalDate.now());
        employee.setActive(true);

        address.setEmployee(employee);

        employee.setAddresses(new ArrayList<>(List.of(address)));

        Employee saved = employeeRepository.save(employee);

        List<AddressResponseDTO> addressDTOs = new ArrayList<>();
        addressDTOs.add(new AddressResponseDTO(
                address.getZipCode(),
                address.getStreet(),
                address.getComplement(),
                address.getUnit(),
                address.getDistrict(),
                address.getCity(),
                address.getUf(),
                address.getState(),
                address.getRegion()
        ));

        return new EmployeeResponseDTO(
                saved.getCpf(),
                saved.getName(),
                saved.getContractStart(),
                saved.getContractTermination(),
                addressDTOs,
                saved.getRequiredHardware(),
                saved.getActive()
        );
    }

    public List<EmployeeResponseDTO> getEmployees(){
        return employeeRepository.findAll().stream().map(this::mapToResponseDTO).toList();
    }

    public EmployeeResponseDTO getEmployeeByCPF(String cpf) {
        Employee employee = employeeRepository.findByEmployeeCPF(cpf);
        return mapToResponseDTO(employee);
    }

    public EmployeeResponseDTO updateEmployee(String cpf, EmployeeUpdateRequestDTO dto) {
        Employee employee = employeeRepository.findById(cpf)
                .orElseThrow(() -> new RuntimeException("Funcionário não encontrado"));

        if (dto.name() != null) employee.setName(dto.name());
        if (dto.phoneNumber() != null) employee.setPhoneNumber(dto.phoneNumber());

        if (dto.zipCode() != null) {
            AddressResponseDTO viaCep = addressService.findByCep(dto.zipCode());

            AddressRequestDTO addressRequest = new AddressRequestDTO(
                    dto.zipCode(),
                    dto.unit(),
                    dto.complement()

            );

            Address updatedAddress = Address.fromViaCepAndRequest(viaCep, addressRequest);
            updatedAddress.setEmployee(employee);

            employee.getAddresses().clear();
            employee.getAddresses().add(updatedAddress);
        }

        Employee updated = employeeRepository.save(employee);
        return mapToResponseDTO(updated);
    }

    public void deleteEmployee(String cpf) {
        Employee employee = employeeRepository.findById(cpf)
                .orElseThrow(() -> new RuntimeException("Funcionário não encontrado"));

        employeeRepository.delete(employee);
    }


    private EmployeeResponseDTO mapToResponseDTO(Employee employee) {
        List<AddressResponseDTO> addressDTOs = employee.getAddresses().stream()
                .map(a -> new AddressResponseDTO(
                        a.getZipCode(),
                        a.getStreet(),
                        a.getComplement(),
                        a.getUnit(),
                        a.getDistrict(),
                        a.getCity(),
                        a.getUf(),
                        a.getState(),
                        a.getRegion()
                ))
                .toList();

        return new EmployeeResponseDTO(
                employee.getCpf(),
                employee.getName(),
                employee.getContractStart(),
                employee.getContractTermination(),
                addressDTOs,
                employee.getRequiredHardware(),
                employee.getActive()
        );
    }
}

