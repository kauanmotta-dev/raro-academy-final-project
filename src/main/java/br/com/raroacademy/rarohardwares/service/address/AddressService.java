package br.com.raroacademy.rarohardwares.service.address;

import br.com.raroacademy.rarohardwares.client.address.AddressClient;
import br.com.raroacademy.rarohardwares.domain.address.dto.AddressResponseDTO;
import br.com.raroacademy.rarohardwares.domain.address.dto.ViaCepResponseDTO;
import br.com.raroacademy.rarohardwares.exceptions.address.InvalidZipCodeException;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AddressService {
    private final AddressClient addressClient;

    public ViaCepResponseDTO findByCep(String cep) {
        log.info("Starting address lookup for zip code: {}", cep);
        ViaCepResponseDTO response;
        try {
            response = addressClient.getCep(cep);
        } catch (FeignException.NotFound e) {
            log.error("Zip code not found: {}", cep, e);
            throw new InvalidZipCodeException("Zip code not found: " + cep);
        } catch (Exception e) {
            log.error("Unexpected error while verifying zip code: {}", cep, e);
            throw new RuntimeException("Unexpected error while verifying zip code: " + cep, e);
        }

        if (response.street() == null || response.city() == null) {
            log.error("Invalid or incomplete zip code: {}", cep);
            throw new InvalidZipCodeException("Invalid or incomplete zip code: " + cep);
        }
        log.info("Completed address lookup successfully for zip code: {}", cep);
        return response;
    }
}
