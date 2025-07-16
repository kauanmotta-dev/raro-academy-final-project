package br.com.raroacademy.rarohardwares.address;

import br.com.raroacademy.rarohardwares.client.address.AddressClient;
import br.com.raroacademy.rarohardwares.domain.address.dto.AddressRequestDTO;
import br.com.raroacademy.rarohardwares.domain.address.dto.AddressResponseDTO;
import br.com.raroacademy.rarohardwares.exceptions.address.InvalidZipCodeException;
import br.com.raroacademy.rarohardwares.service.address.AddressService;
import feign.FeignException;
import feign.Request;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AddressServiceTest {
    @Mock
    private AddressClient addressClient;

    @InjectMocks
    private AddressService addressService;

//    @Test
//    public void mustReturnCorrectAddress() {
//        // Arrange
//        String zipCode = "01001-000";
//        String unit = "12";
//        String complement = "AP410B";
//        AddressRequestDTO request = new AddressRequestDTO(zipCode,unit, complement);
//
//        AddressResponseDTO mockResponse = new AddressResponseDTO(
//                "01001-000",
//                "Praça da Sé",
//                "AP410B",
//                "12",
//                "Sé",
//                "São Paulo",
//                "SP",
//                "São Paulo",
//                "Sudeste"
//        );
//
//        when(addressClient.getCep(zipCode)).thenReturn(mockResponse);
//
//        // Act
//        AddressResponseDTO response = addressService.findByCep(request.zipCode());
//
//        // Assert
//        assertEquals("01001-000", response.zipCode());
//        assertEquals("Praça da Sé", response.street());
//        assertEquals("AP410B", response.complement());
//        assertEquals("12", response.unit());
//        assertEquals("Sé", response.district());
//        assertEquals("São Paulo", response.city());
//        assertEquals("SP", response.uf());
//        assertEquals("São Paulo", response.state());
//        assertEquals("Sudeste", response.region());
//    }

    @Test
    public void shouldThrowInvalidZipCodeExceptionWhenZipCodeNotFound() {
        // Arrange
        String zipCode = "99999-999";
        Request request = Request.create(Request.HttpMethod.GET, "/dummy", Map.of(), null, null, null);

        FeignException notFoundException = new FeignException.NotFound("Not Found", request, null, null);
        when(addressClient.getCep(zipCode)).thenThrow(notFoundException);

        // Act
        InvalidZipCodeException exception = assertThrows(InvalidZipCodeException.class, () -> {
            addressService.findByCep(zipCode);
        });

        // Assert
        assertEquals("Zip code not found: 99999-999", exception.getMessage());
    }

//    @Test
//    public void shouldThrowInvalidZipCodeExceptionWhenStreetOrCityIsNull() {
//        // Arrange
//        String zipCode = "12345-678";
//        AddressResponseDTO invalidResponse = new AddressResponseDTO(
//                "12345-678", null, null, null, null, null, null, null, null
//        );
//
//        when(addressClient.getCep(zipCode)).thenReturn(invalidResponse);
//
//        // Act
//        InvalidZipCodeException exception = assertThrows(InvalidZipCodeException.class, () -> {
//            addressService.findByCep(zipCode);
//        });
//
//        // Assert
//        assertEquals("Invalid or incomplete zip code: 12345-678", exception.getMessage());
//    }

    @Test
    public void shouldThrowRuntimeExceptionForUnexpectedErrors() {
        // Arrange
        String zipCode = "12345-678";
        when(addressClient.getCep(zipCode)).thenThrow(new RuntimeException("Connection timeout"));

        // Act
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            addressService.findByCep(zipCode);
        });

        // Assert
        assertTrue(exception.getMessage().contains("Unexpected error while verifying zip code"));
    }

}