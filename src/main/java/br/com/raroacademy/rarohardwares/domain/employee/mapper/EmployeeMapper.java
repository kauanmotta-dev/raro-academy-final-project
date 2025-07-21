package br.com.raroacademy.rarohardwares.domain.employee.mapper;

import br.com.raroacademy.rarohardwares.domain.address.dto.AddressResponseDTO;
import br.com.raroacademy.rarohardwares.domain.address.mapper.AddressMapper;
import br.com.raroacademy.rarohardwares.domain.employee.dto.EmployeeResponseDTO;
import br.com.raroacademy.rarohardwares.domain.employee.entity.Employee;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class EmployeeMapper {

    private final AddressMapper addressMapper;

    public EmployeeResponseDTO toResponseDTO(Employee employee) {
        List<AddressResponseDTO> addressDTOs = employee.getAddresses().stream()
                .map(addressMapper::toAddressResponseDTO)
                .toList();

        return new EmployeeResponseDTO(
                employee.getId(),
                employee.getCpf(),
                employee.getName(),
                employee.getPhoneNumber(),
                employee.getContractStart(),
                employee.getContractTermination(),
                addressDTOs
        );
    }


}