package br.com.raroacademy.EquipamentosRaros.domain.dto.response;

import jakarta.persistence.Entity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResponseHardwareDTO {

    private String serialNumber;
    private String model;
    private String brand;
    private LocalDate dateAcquisition;
    private String specifications;
    private LocalDate usageTime;
    private boolean damaged;
    private boolean active;
}