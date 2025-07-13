package br.com.raroacademy.rarohardwares.domain.hardware.hardwaremovement.entity;

import br.com.raroacademy.rarohardwares.domain.employee.entity.Employee;
import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.Hardware;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Builder
@Table(name ="hardware_movement")
public class HardwareMovement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    private Employee employee;
    @ManyToOne
    private List<Hardware> hardware;
    @Enumerated(EnumType.STRING)
    private TypeMovement type;
    private LocalDateTime dateTimeRequest;
    private String observation;
}
