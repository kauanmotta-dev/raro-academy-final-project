package br.com.raroacademy.rarohardwares.domain.hardware.hardwareshipment.identity;

import br.com.raroacademy.rarohardwares.domain.employee.entity.Employee;
import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.Hardware;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaremovement.entity.HardwareMovement;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "hardware_shipment")
public class HardwareShipment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Employee employee;

    @ManyToOne
    private Hardware hardware;

    @ManyToOne
    private HardwareMovement hardwareMovement;

    private LocalDate hardwareShippingDate;
    private LocalDate hardwareEmployeeReceivedDate;
    private LocalDate hardwareReturnDate;
    private LocalDate hardwareInstitutionReceivedDate;
    private String observation;
    }