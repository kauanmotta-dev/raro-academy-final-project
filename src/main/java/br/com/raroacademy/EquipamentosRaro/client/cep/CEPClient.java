package br.com.raroacademy.EquipamentosRaro.client.cep;

import br.com.raroacademy.EquipamentosRaro.domain.cep.dto.CEPResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "cepClient", url = "https://viacep.com.br")
public interface CEPClient {
    @GetMapping("/ws/{cep}/json/")
    CEPResponseDTO getCep(@PathVariable String cep);
}
