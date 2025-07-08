package br.com.raroacademy.EquipamentosRaros.service;

import br.com.raroacademy.EquipamentosRaros.client.CEPClient;
import br.com.raroacademy.EquipamentosRaros.domain.cep.dto.CEPRequestDTO;
import br.com.raroacademy.EquipamentosRaros.domain.cep.dto.CEPResponseDTO;
import org.springframework.beans.factory.annotation.Autowired;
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
