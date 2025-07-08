package br.com.raroacademy.EquipamentosRaros.client;

import br.com.raroacademy.EquipamentosRaros.domain.cep.dto.CEPResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "cepClient", url = "https://viacep.com.br")
public interface CEPClient {
    @GetMapping("/ws/{cep}/json/")
    CEPResponseDTO getCep(@PathVariable String cep);
}
