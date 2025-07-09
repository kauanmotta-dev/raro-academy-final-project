package br.com.raroacademy.rarohardwares.service.address;

import br.com.raroacademy.rarohardwares.client.address.AddressClient;
import br.com.raroacademy.rarohardwares.domain.address.dto.AddressResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AddressService {
    private final AddressClient addressClient;

    public AddressResponseDTO findByCep(String cep) {
        try {
            AddressResponseDTO response = addressClient.getCep(cep);

            if (response.street() == null || response.city() == null) {
                throw new RuntimeException("CEP inválido ou não encontrado.");
            }

            return response;

        } catch (Exception e) {
            throw new RuntimeException("Erro ao consultar o CEP: " + cep, e);
        }
    }
}
