package br.com.raroacademy.rarohardwares.domain.hardware.requiredhardware.entity;

import br.com.raroacademy.rarohardwares.domain.employee.entity.Employee;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.entity.HardwareTypes;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "required_hardwares")
public class RequiredHardware {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long idRequiredHardware;

        private Integer quantityNeeded;

        @ManyToOne
        @JoinColumn(name = "id_employee")
        private Employee idEmployee;

        @ManyToOne
        @JoinColumn(name = "id_type")
        private HardwareTypes idHardwareTypes;
}
