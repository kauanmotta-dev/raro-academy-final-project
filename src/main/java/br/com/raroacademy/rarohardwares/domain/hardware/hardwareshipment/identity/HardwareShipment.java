package br.com.raroacademy.rarohardwares.domain.hardware.hardwareshipment.identity;

import br.com.raroacademy.rarohardwares.domain.employee.entity.Employee;
import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.Hardware;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaremovement.entity.HardwareMovement;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "hardware_registration")
public class HardwareShipment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Employee employee;

    @OneToMany
    @JoinColumn(name = "hardware_registration_id")
    private List<Hardware> hardware;

    @ManyToOne
    private HardwareMovement hardwareMovement;

    private LocalDate hardwareShipping;
    private LocalDate hardwareReceivedDate;
    private LocalDate hardwareReturnDate;
    private String observation;
    }