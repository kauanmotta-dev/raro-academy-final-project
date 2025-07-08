package br.com.raroacademy.EquipamentosRaros.domain.dto.request;

import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RequestEmployeeDTO {

    @NotBlank
    private int cpf;

    @NotBlank
    private String name;

    private List<RequestAddressDTO> addresses;
    private int phoneNumber;
}
