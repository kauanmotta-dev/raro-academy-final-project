package br.com.raroacademy.rarohardwares.domain.address.entity;

import br.com.raroacademy.rarohardwares.domain.employee.entity.Employee;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;


import java.time.Instant;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "addresses")
public class Address {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "employee_id")
    private Employee employee;

    private String zipCode;
    private String street;
    private String complement;
    private String unit;
    private String district;
    private String city;
    private String uf;
    private String state;
    private String region;

//    @CreationTimestamp
//    private Instant createdOn;
//    @UpdateTimestamp
//    private Instant lastUpdatedOn;

}

