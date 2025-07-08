package br.com.raroacademy.EquipamentosRaro.service;

import br.com.raroacademy.EquipamentosRaro.client.cep.CEPClient;
import br.com.raroacademy.EquipamentosRaro.domain.cep.dto.CEPRequestDTO;
import br.com.raroacademy.EquipamentosRaro.domain.cep.dto.CEPResponseDTO;
import org.springframework.stereotype.Service;

@Service
public class CEPService {


    final CEPClient cepClient;

    public CEPService(CEPClient cepClient) {
        this.cepClient = cepClient;
    }

    public CEPResponseDTO getCEP(CEPRequestDTO request){
         CEPResponseDTO response = cepClient.getCep(request.cep());

         return response;
    }
}
