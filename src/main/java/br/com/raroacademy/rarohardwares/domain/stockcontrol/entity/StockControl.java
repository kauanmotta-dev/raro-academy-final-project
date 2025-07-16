package br.com.raroacademy.rarohardwares.domain.stockcontrol.entity;

import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.Hardware;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "stock_control")
public class StockControl {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    private Hardware hardware;

    private Integer quantity;
    private Integer minimumQuantity;
    private LocalDate HardwareReceivedDate;
    private LocalDate HardwareExitDate;



}