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

    private String cep;
    private String logradouro;
    private String complemento;
    private String unidade;
    private String bairro;
    private String localidade;
    private String uf;
    private String estado;
    private String regiao;

    public static Address fromDTO(AddressResponseDTO dto, AddressRequestDTO request) {
        Address address = new Address();
        address.setCep(dto.cep());
        address.setLogradouro(dto.logradouro());

        address.setComplemento(request.complemento());
        address.setUnidade(request.unidade());

        address.setBairro(dto.bairro());
        address.setLocalidade(dto.localidade());
        address.setUf(dto.uf());
        address.setEstado(dto.estado());
        address.setRegiao(dto.regiao());
        return address;
    }

}

