package br.com.raroacademy.EquipamentosRaros;
import br.com.raroacademy.EquipamentosRaros.domain.cep.dto.CEPRequestDTO;
import br.com.raroacademy.EquipamentosRaros.domain.cep.dto.CEPResponseDTO;
import br.com.raroacademy.EquipamentosRaros.client.CEPClient;
import br.com.raroacademy.EquipamentosRaros.service.CEPService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class CEPServiceTest {

    @Mock
    private CEPClient cepClient;

    @InjectMocks
    private CEPService cepService;

    @Test
    public void deveRetornarCidadeCorretaParaOCep() {
        // Arrange
        String cep = "01001-000";
        CEPRequestDTO request = new CEPRequestDTO(cep);

        CEPResponseDTO mockResponse = new CEPResponseDTO(
                "01001-000",
                "Praça da Sé",
                "lado ímpar",
                "",
                "Sé",
                "São Paulo",
                "SP",
                "São Paulo",
                "Sudeste",
                "3550308",
                "1004",
                "11",
                "7107"
        );

        when(cepClient.getCep(cep)).thenReturn(mockResponse);

        // Act
        CEPResponseDTO resposta = cepService.getCEP(request);

        // Assert
        assertEquals("São Paulo", resposta.localidade());
    }
}