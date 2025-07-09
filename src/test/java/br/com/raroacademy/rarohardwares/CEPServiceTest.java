package br.com.raroacademy.rarohardwares;

import br.com.raroacademy.rarohardwares.client.address.CEPClient;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
public class CEPServiceTest {

}
//    @Test
//    public void deveRetornarCidadeCorretaParaOCep() {
//        // Arrange
//        String cep = "01001-000";
//        AddressRequestDTO request = new AddressRequestDTO(cep,"12", "ap410B");
//
//        AddressResponseDTO mockResponse = new AddressResponseDTO(
//                "01001-000",
//                "Praça da Sé",
//                "ap410B",
//                "12",
//                "Sé",
//                "São Paulo",
//                "SP",
//                "São Paulo",
//                "Sudeste"
//        );
//
//        when(cepClient.getCep(cep)).thenReturn(mockResponse);
//
//        // Act
//        AddressResponseDTO resposta = cepService.getCEP(request);
//
//        // Assert
//        assertEquals("São Paulo", resposta.localidade());
//    }
//}