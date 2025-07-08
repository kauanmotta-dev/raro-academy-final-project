package br.com.raroacademy.rarohardwares.service;

import br.com.raroacademy.rarohardwares.client.address.CEPClient;
import br.com.raroacademy.rarohardwares.domain.address.dto.AddressRequestDTO;
import br.com.raroacademy.rarohardwares.domain.address.dto.AddressResponseDTO;
import org.springframework.stereotype.Service;

@Service
public class CEPService {


    final CEPClient cepClient;

    public CEPService(CEPClient cepClient) {
        this.cepClient = cepClient;
    }

    public AddressResponseDTO getCEP(AddressRequestDTO request){
         AddressResponseDTO response = cepClient.getCep(request.cep());

         return response;
    }
}
