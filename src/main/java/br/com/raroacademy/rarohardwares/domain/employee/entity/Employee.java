package br.com.raroacademy.rarohardwares.domain.employee.entity;

import br.com.raroacademy.rarohardwares.domain.address.entity.Address;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "employee")
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String cpf;
    private String name;
    private LocalDate contractStart;
    private LocalDate contractTermination;
    private Address address;
    private int telephone;
    private boolean ativo;

    @OneToMany
    private List<Address> addresses = new ArrayList<>();
}

