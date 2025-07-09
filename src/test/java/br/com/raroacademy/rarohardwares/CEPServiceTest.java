package br.com.raroacademy.rarohardwares;

import br.com.raroacademy.rarohardwares.client.address.AddressClient;
import br.com.raroacademy.rarohardwares.domain.address.dto.AddressRequestDTO;
import br.com.raroacademy.rarohardwares.domain.address.dto.AddressResponseDTO;
import br.com.raroacademy.rarohardwares.service.address.AddressService;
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
    private AddressClient addressClient;

    @InjectMocks
    private AddressService addressService;

    @Test
    public void deveRetornarCidadeCorretaParaOCep() {
        // Arrange
        String zipCode = "01001-000";
        AddressRequestDTO request = new AddressRequestDTO(zipCode,"12", "ap410B");

        AddressResponseDTO mockResponse = new AddressResponseDTO(
                "01001-000",
                "Praça da Sé",
                "ap410B",
                "12",
                "Sé",
                "Curitiba",
                "SP",
                "São Paulo",
                "Sudeste"
        );

        when(addressClient.getCep(zipCode)).thenReturn(mockResponse);

        // Act
        AddressResponseDTO resposta = addressService.findByCep(request.zipCode());

        // Assert
        assertEquals("São Paulo", resposta.city());
    }
}