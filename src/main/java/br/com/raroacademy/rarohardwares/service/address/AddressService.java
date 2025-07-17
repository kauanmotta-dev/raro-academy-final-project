package br.com.raroacademy.rarohardwares.service.address;

import br.com.raroacademy.rarohardwares.client.address.AddressClient;
import br.com.raroacademy.rarohardwares.domain.address.dto.AddressResponseDTO;
import br.com.raroacademy.rarohardwares.domain.address.dto.ViaCepResponseDTO;
import br.com.raroacademy.rarohardwares.exceptions.address.InvalidZipCodeException;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AddressService {
    private final AddressClient addressClient;

    public ViaCepResponseDTO findByCep(String cep) {
        ViaCepResponseDTO response;
        try {
            response = addressClient.getCep(cep);
        } catch (FeignException.NotFound e) {
            throw new InvalidZipCodeException("Zip code not found: " + cep);
        } catch (Exception e) {
            throw new RuntimeException("Unexpected error while verifying zip code: " + cep, e);
        }

        if (response.street() == null || response.city() == null) {
            throw new InvalidZipCodeException("Invalid or incomplete zip code: " + cep);
        }

        return response;
    }
}
