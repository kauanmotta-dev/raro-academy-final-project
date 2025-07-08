package br.com.raroacademy.EquipamentosRaros.domain.dto.response;

import jakarta.persistence.Entity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResponseUserDTO {

    private long id;
    private String name;
    private String email;
}
