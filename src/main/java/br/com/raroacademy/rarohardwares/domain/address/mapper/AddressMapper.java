package br.com.raroacademy.rarohardwares.domain.address.mapper;

import br.com.raroacademy.rarohardwares.domain.address.dto.AddressRequestDTO;
import br.com.raroacademy.rarohardwares.domain.address.dto.AddressResponseDTO;
import br.com.raroacademy.rarohardwares.domain.address.dto.ViaCepResponseDTO;
import br.com.raroacademy.rarohardwares.domain.address.entity.Address;
import jakarta.validation.Valid;
import org.springframework.stereotype.Component;

@Component
public class AddressMapper {
    public AddressResponseDTO toAddressResponseDTO(ViaCepResponseDTO viaCep) {
        return new AddressResponseDTO(
                viaCep.zipCode(),
                viaCep.street(),
                viaCep.complement(),
                viaCep.unit(),
                viaCep.district(),
                viaCep.city(),
                viaCep.uf(),
                viaCep.state(),
                viaCep.region()
        );
    }

    public AddressResponseDTO toAddressResponseDTO(Address address) {
        return new AddressResponseDTO(
                address.getZipCode(),
                address.getStreet(),
                address.getComplement(),
                address.getUnit(),
                address.getDistrict(),
                address.getCity(),
                address.getUf(),
                address.getState(),
                address.getRegion()
        );
    }

    public Address toEntity(AddressResponseDTO viaCep, AddressRequestDTO request) {
        Address address = new Address();
        address.setZipCode(viaCep.zipCode());
        address.setStreet(viaCep.street());
        address.setComplement(request.complement());
        address.setUnit(request.unit());
        address.setDistrict(viaCep.district());
        address.setCity(viaCep.city());
        address.setUf(viaCep.uf());
        address.setState(viaCep.state());
        address.setRegion(viaCep.region());
        return address;
    }
}

