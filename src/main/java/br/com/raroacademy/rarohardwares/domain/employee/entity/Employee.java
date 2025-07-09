package br.com.raroacademy.rarohardwares.domain.employee.entity;

import br.com.raroacademy.rarohardwares.domain.address.entity.Address;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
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
    private String cpf;
    @NotBlank
    private String name;
    private LocalDate contractStart;
    private LocalDate contractTermination;
    @NotBlank
    private String phoneNumber;
    private Boolean active;

    @OneToMany(mappedBy = "employee", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Address> addresses = new ArrayList<>();

}

