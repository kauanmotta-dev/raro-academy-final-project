package br.com.raroacademy.rarohardwares.client.address;

import br.com.raroacademy.rarohardwares.domain.address.dto.AddressResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "cepClient", url = "https://viacep.com.br")
public interface AddressClient {
    @GetMapping("/ws/{zipCode}/json/")
    AddressResponseDTO getCep(@PathVariable String zipCode);
}
