package br.com.raroacademy.rarohardwares.domain.hardwareregistration.identity;

import br.com.raroacademy.rarohardwares.domain.employee.entity.Employee;
import br.com.raroacademy.rarohardwares.domain.hardware.entity.Hardware;
import br.com.raroacademy.rarohardwares.domain.hardwaremovement.entity.HardwareMovement;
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
public class HardwareRegistration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Employee employee;

    @ManyToOne
    private List<Hardware> hardware;
    private HardwareMovement hardwareMovement;
    private LocalDate hardwareShipping;
    private LocalDate hardwareReceivedDate;
    private LocalDate hardwareReturnDate;
    private String observation;



    }
