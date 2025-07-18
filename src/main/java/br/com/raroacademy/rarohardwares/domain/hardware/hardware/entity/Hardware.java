package br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity;

import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.entity.HardwareTypes;
import jakarta.persistence.*;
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
    private LocalDate dateOutOfCommission;
    private Integer usageTime;
    private String supplierRegion;
    private LocalDate purchaseDate;
    @Enumerated(EnumType.STRING)
    private HardwareStatus status;

    @ManyToOne
    @JoinColumn(name = "id_type")
    private HardwareTypes idType;
}

