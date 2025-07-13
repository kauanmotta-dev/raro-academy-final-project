package br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "hardware")
public class Hardware {

    @Id
    private String serialNumber;
    private String model;
    private String brand;
    private LocalDate dateAcquisition;
    private String specifications;
    private Integer usageTime;
    private HardwareStatus status;
}

