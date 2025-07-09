package br.com.raroacademy.rarohardwares.domain.address.entity;

import br.com.raroacademy.rarohardwares.domain.address.dto.AddressRequestDTO;
import br.com.raroacademy.rarohardwares.domain.address.dto.AddressResponseDTO;
import br.com.raroacademy.rarohardwares.domain.employee.entity.Employee;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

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
    @JoinColumn(name = "employee_cpf")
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


    public static Address fromViaCepAndRequest(AddressResponseDTO dto, AddressRequestDTO request) {
        Address address = new Address();
        address.setZipCode(dto.zipCode());
        address.setStreet(dto.street());

        address.setComplement(request.complement());
        address.setUnit(request.unit());

        address.setDistrict(dto.district());
        address.setCity(dto.city());
        address.setUf(dto.uf());
        address.setState(dto.state());
        address.setRegion(dto.region());
        return address;
    }

}

