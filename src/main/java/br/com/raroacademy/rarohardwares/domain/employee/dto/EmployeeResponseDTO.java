package br.com.raroacademy.rarohardwares.domain.employee.dto;

import br.com.raroacademy.rarohardwares.domain.address.dto.AddressResponseDTO;

import java.time.LocalDate;
import java.util.List;

public record EmployeeResponseDTO (
        String cpf,
        String name,
        LocalDate contractStart,
        LocalDate contractTermination,
        List<AddressResponseDTO> adresses,
        String requiredHardware,
        Boolean active
) {
}
