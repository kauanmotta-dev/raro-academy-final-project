package br.com.raroacademy.EquipamentosRaros.domain.dto.response;

import jakarta.persistence.Entity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResponseEmployeeDTO {

    private int cpf;
    private String name;
    private LocalDate contractStart;
    private LocalDate contractTermination;
    private List<ResponseAddressDTO> adresses;
    private boolean active;
}
