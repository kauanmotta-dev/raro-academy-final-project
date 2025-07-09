package br.com.raroacademy.rarohardwares.service.employee;

import br.com.raroacademy.rarohardwares.client.address.CEPClient;
import br.com.raroacademy.rarohardwares.domain.address.dto.AddressRequestDTO;
import br.com.raroacademy.rarohardwares.domain.address.entity.Address;
import br.com.raroacademy.rarohardwares.domain.address.dto.AddressResponseDTO;
import br.com.raroacademy.rarohardwares.domain.employee.dto.EmployeeResponseDTO;
import br.com.raroacademy.rarohardwares.domain.employee.dto.EmployeeRequestDTO;
import br.com.raroacademy.rarohardwares.domain.employee.dto.EmployeeUpdateRequestDTO;
import br.com.raroacademy.rarohardwares.domain.employee.entity.Employee;
import br.com.raroacademy.rarohardwares.repository.employee.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final CEPClient cepClient;

    public EmployeeResponseDTO createEmployee(EmployeeRequestDTO dto) {
        AddressResponseDTO viaCep = cepClient.getCep(dto.cep());

        Address address = new Address();
        address.setCep(dto.cep());
        address.setLogradouro(viaCep.logradouro());
        address.setBairro(viaCep.bairro());
        address.setUf(viaCep.uf());
        address.setLocalidade(viaCep.localidade());
        address.setEstado(viaCep.estado());
        address.setRegiao(viaCep.regiao());
        address.setComplemento(dto.complemento());
        address.setUnidade(dto.numero());

        Employee employee = new Employee();
        employee.setCpf(dto.cpf());
        employee.setName(dto.name());
        employee.setPhoneNumber(dto.phoneNumber());
        employee.setContractStart(LocalDate.now());
        employee.setActive(true);

        address.setEmployee(employee);

        employee.setAddresses(new ArrayList<>(List.of(address)));

        Employee saved = employeeRepository.save(employee);

        List<AddressResponseDTO> addressDTOs = new ArrayList<>();
        addressDTOs.add(new AddressResponseDTO(
                address.getCep(),
                address.getLogradouro(),
                address.getComplemento(),
                address.getUnidade(),
                address.getBairro(),
                address.getLocalidade(),
                address.getUf(),
                address.getEstado(),
                address.getRegiao()
        ));

        return new EmployeeResponseDTO(
                saved.getCpf(),
                saved.getName(),
                saved.getContractStart(),
                saved.getContractTermination(),
                addressDTOs,
                saved.getActive()
        );
    }

    public List<EmployeeResponseDTO> getEmployees(){
        return employeeRepository.findAll().stream().map(this::mapToResponseDTO).toList();
    }

    public EmployeeResponseDTO getEmployeeByCPF(String cpf) {
        Employee employee = employeeRepository.findById(cpf)
                .orElseThrow(() -> new RuntimeException("Funcionário não encontrado"));

        return mapToResponseDTO(employee);
    }

    public EmployeeResponseDTO updateEmployee(String cpf, EmployeeUpdateRequestDTO dto) {
        Employee employee = employeeRepository.findById(cpf)
                .orElseThrow(() -> new RuntimeException("Funcionário não encontrado"));

        if (dto.name() != null) employee.setName(dto.name());
        if (dto.phoneNumber() != null) employee.setPhoneNumber(dto.phoneNumber());

        if (dto.cep() != null) {
            AddressResponseDTO viaCep = cepClient.getCep(dto.cep());

            AddressRequestDTO addressRequest = new AddressRequestDTO(
                    dto.cep(),
                    dto.numero(),
                    dto.complemento()

            );

            Address updatedAddress = Address.fromDTO(viaCep, addressRequest);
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
                    a.getCep(),
                    a.getLogradouro(),
                    a.getComplemento(),
                    a.getUnidade(),
                    a.getBairro(),
                    a.getLocalidade(),
                    a.getUf(),
                    a.getEstado(),
                    a.getRegiao()
            ))
            .toList();

    return new EmployeeResponseDTO(
            employee.getCpf(),
            employee.getName(),
            employee.getContractStart(),
            employee.getContractTermination(),
            addressDTOs,
            employee.getActive()
    );
}
}

