package br.com.raroacademy.EquipamentosRaro;

import br.com.raroacademy.EquipamentosRaro.client.cep.CEPClient;
import br.com.raroacademy.EquipamentosRaro.domain.cep.dto.CEPRequestDTO;
import br.com.raroacademy.EquipamentosRaro.domain.cep.dto.CEPResponseDTO;
import br.com.raroacademy.EquipamentosRaro.service.CEPService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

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