package br.com.raroacademy.rarohardwares;

import br.com.raroacademy.rarohardwares.client.address.CEPClient;
import br.com.raroacademy.rarohardwares.domain.address.dto.AddressRequestDTO;
import br.com.raroacademy.rarohardwares.domain.address.dto.AddressResponseDTO;
import br.com.raroacademy.rarohardwares.service.CEPService;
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
        AddressRequestDTO request = new AddressRequestDTO(cep);

        AddressResponseDTO mockResponse = new AddressResponseDTO(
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
        AddressResponseDTO resposta = cepService.getCEP(request);

        // Assert
        assertEquals("São Paulo", resposta.localidade());
    }
}