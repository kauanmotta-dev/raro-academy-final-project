package br.com.raroacademy.EquipamentosRaros.domain.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "hardware")
public class Hardware {

    @Id
    private String serialNumber;
    private String model;
    private String brand;
    private LocalDate dateAcquisition;
    private String specifications;
    private LocalDate usageTime;
    private boolean damaged;
    private boolean active;
}
