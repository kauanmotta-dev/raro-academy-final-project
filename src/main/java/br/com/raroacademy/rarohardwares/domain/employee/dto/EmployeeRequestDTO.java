package br.com.raroacademy.rarohardwares.domain.employee.dto;

import br.com.raroacademy.rarohardwares.domain.address.dto.AddressRequestDTO;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

public record EmployeeRequestDTO(
        @NotBlank
         String cpf,

        @NotBlank
         String name,

         List<AddressRequestDTO> addresses,
         int phoneNumber
) {}

