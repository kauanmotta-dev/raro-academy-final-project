package br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity;

import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.entity.HardwareTypes;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Map;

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

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, String> specifications;

    private String supplierRegion;
    private LocalDate purchaseDate;

    @Enumerated(EnumType.STRING)
    private HardwareStatus status;

    @ManyToOne
    @JoinColumn(name = "id_type")
    private HardwareTypes idType;

    public Long getUsageTime (){
        return ChronoUnit.DAYS.between(dateAcquisition, LocalDate.now());
    }
 }

