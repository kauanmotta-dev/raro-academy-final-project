package br.com.raroacademy.rarohardwares.domain.employee.entity;

import br.com.raroacademy.rarohardwares.domain.address.entity.Address;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "employees")
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true)
    private String cpf;
    private String name;
    @Column(name = "contract_start")
    private LocalDate contractStart;
    @Column(name = "contract_termination")
    private LocalDate contractTermination;
    @Column(name = "phone_number")
    private String phoneNumber;
//    @Column(name = "required_hardware")
//    private String requiredHardware;
    @OneToMany(mappedBy = "employee", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Address> addresses = new ArrayList<>();

    public boolean isInactive() {
        return this.contractTermination != null && !this.contractTermination.isAfter(LocalDate.now());
    }
}

