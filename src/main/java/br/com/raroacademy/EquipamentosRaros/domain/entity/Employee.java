package br.com.raroacademy.EquipamentosRaros.domain.entity;

import jakarta.annotation.security.RunAs;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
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
@Table(name = "employee")
public class Employee {

    @Id
    private int cpf;
    private String name;
    private LocalDate contractStart;
    private LocalDate contractTermination;
    private Address address;
    private int phoneNumber;
    private boolean ativo;

    @OneToMany
    private List<Address> addresses = new ArrayList<>();
}
