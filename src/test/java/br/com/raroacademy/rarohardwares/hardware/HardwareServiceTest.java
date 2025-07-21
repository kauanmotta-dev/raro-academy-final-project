package br.com.raroacademy.rarohardwares.hardware;

import br.com.raroacademy.rarohardwares.domain.hardware.hardware.dto.HardwareRequestDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardware.dto.HardwareResponseDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.Hardware;
import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.HardwareStatus;
import br.com.raroacademy.rarohardwares.domain.hardware.hardware.mapper.HardwareMapper;
import br.com.raroacademy.rarohardwares.exception.hardware.HardwareNotFoundException;
import br.com.raroacademy.rarohardwares.exception.hardware.HardwareStatusException;
import br.com.raroacademy.rarohardwares.exception.hardware.HardwareValidationException;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareRepository;
import br.com.raroacademy.rarohardwares.service.hardware.HardwareService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class HardwareServiceTest {

    private HardwareRepository hardwareRepository;
    private HardwareService hardwareService;
    private Hardware hardware1, hardware2;

    @BeforeEach
    void setUp() {
        hardwareRepository = mock(HardwareRepository.class);
        hardwareService = new HardwareService(hardwareRepository, new HardwareMapper());

        hardware1 = new Hardware();
        hardware1.setSerialNumber("SN001");
        hardware1.setModel("Modelo A");
        hardware1.setBrand("Dell");
        hardware1.setDateAcquisition(LocalDate.of(2023, 1, 10));
        Map<String, String> specifications1 = new HashMap<>();
        specifications1.put("CPU", "Intel i5");
        specifications1.put("RAM", "8GB");
        hardware1.setSpecifications(specifications1);
        hardware1.setStatus(HardwareStatus.AVAILABLE);

        hardware2 = new Hardware();
        hardware2.setSerialNumber("SN002");
        hardware2.setModel("Modelo B");
        hardware2.setBrand("HP");
        hardware2.setDateAcquisition(LocalDate.of(2024, 3, 5));
        Map<String, String> specification2 = new HashMap<>();
        specification2.put("CPU", "Ryzen 5");
        specification2.put("RAM", "16GB");
        hardware2.setSpecifications(specification2);
        hardware2.setStatus(HardwareStatus.UNAVAILABLE);
    }

    @Test
    void shouldRegisterHardwareSuccessfully() {

        HardwareRequestDTO dto = new HardwareRequestDTO(
                "ABC123",
                "Dell XPS",
                "Dell",
                LocalDate.of(2025, 1, 1),
                HardwareStatus.AVAILABLE,
                null
        );

        when(hardwareRepository.existsById(dto.serialNumber())).thenReturn(false);

        HardwareResponseDTO response = hardwareService.registerHardware(dto);

        assertEquals("ABC123", response.serialNumber());
        assertEquals("Dell XPS", response.model());
        assertEquals(HardwareStatus.AVAILABLE, response.status());
        verify(hardwareRepository).save(any(Hardware.class));
    }

    @Test
    void shouldThrowExceptionWhenSerialNumberAlreadyExistsInRegisterHardware() {

        HardwareRequestDTO dto = new HardwareRequestDTO(
                "ABC123",
                "Dell XPS",
                "Dell",
                LocalDate.of(2025, 1, 1),
                HardwareStatus.AVAILABLE,
                null
        );

        when(hardwareRepository.existsById(dto.serialNumber())).thenReturn(true);

        assertThrows(HardwareValidationException.class, () -> hardwareService.registerHardware(dto));
        verify(hardwareRepository, never()).save(any());
    }

    @Test
    void shouldUpdateStatusOfMultipleHardware() {

        List<Hardware> listHardware = List.of(hardware1, hardware2);
        when(hardwareRepository.findBySerialNumberIn(List.of("SN001", "SN002"))).thenReturn(listHardware);

        List<HardwareResponseDTO> listResponses = hardwareService.updateHardware(
                List.of("SN001", "SN002"), HardwareStatus.UNAVAILABLE
        );

        assertEquals(2, listResponses.size());
        assertEquals(HardwareStatus.UNAVAILABLE, hardware1.getStatus());
        assertEquals(HardwareStatus.UNAVAILABLE, hardware2.getStatus());
        verify(hardwareRepository).saveAll(listHardware);
    }

    @Test
    void shouldThrowExceptionIfNoHardwareFoundInUpdateHardware() {

        when(hardwareRepository.findBySerialNumberIn(List.of("INVALID1", "INVALID2")))
                .thenReturn(List.of());


        assertThrows(HardwareNotFoundException.class, () ->
                hardwareService.updateHardware(List.of("INVALID1", "INVALID2"), HardwareStatus.MAINTENANCE)
        );

        verify(hardwareRepository, never()).saveAll(any());
    }

    @Test
    void shouldThrowExceptionIfStatusIsNullInUpdateHardware() {


        when(hardwareRepository.findBySerialNumberIn(List.of("SN001"))).thenReturn(List.of(hardware1));


        assertThrows(HardwareValidationException.class, () ->
                hardwareService.updateHardware(List.of("SN001"), null)
        );

        verify(hardwareRepository, never()).saveAll(any());
    }

    @Test
    void shouldDeleteHardwareSuccessfully() {

        List<String> serials = List.of("SN001", "SN002");
        List<Hardware> found = List.of(hardware1, hardware2);

        when(hardwareRepository.findBySerialNumberIn(serials)).thenReturn(found);

        assertDoesNotThrow(() -> hardwareService.deleteHardware(serials));

        verify(hardwareRepository).deleteAll(found);
    }

    @Test
    void shouldThrowExceptionWhenSomeSerialsNotFoundInDeleteHardware() {

        List<String> serials = List.of("SN001", "SN002");
        List<Hardware> onlyOneFound = List.of(hardware1);

        when(hardwareRepository.findBySerialNumberIn(serials)).thenReturn(onlyOneFound);

        assertThrows(HardwareNotFoundException.class, () -> hardwareService.deleteHardware(serials));
        verify(hardwareRepository, never()).deleteAll(any());
    }

    @Test
    void shouldThrowExceptionWhenListIsEmptyOrNullInDeleteHardware() {

        assertThrows(HardwareValidationException.class, () ->
                hardwareService.deleteHardware(List.of())
        );

        assertThrows(HardwareValidationException.class, () ->
                hardwareService.deleteHardware(null)
        );

        verify(hardwareRepository, never()).deleteAll(any());
    }

    @Test
    void shouldReturnAllHardware() {

        when(hardwareRepository.findAll()).thenReturn(List.of(hardware1, hardware2));

        List<HardwareResponseDTO> responses = hardwareService.findAllHardwares();

        // then
        assertEquals(2, responses.size());
        assertEquals("SN001", responses.get(0).serialNumber());
        assertEquals("SN002", responses.get(1).serialNumber());
        verify(hardwareRepository).findAll();
    }

    @Test
    void shouldReturnEmptyListWhenNoHardwareExistInFindAllHardware() {

        when(hardwareRepository.findAll()).thenReturn(List.of());

        List<HardwareResponseDTO> responses = hardwareService.findAllHardwares();

        assertNotNull(responses);
        assertTrue(responses.isEmpty());
        verify(hardwareRepository).findAll();
    }

    @Test
    void shouldReturnHardwareBySerials() {

        List<String> inputSerials = List.of("SN001", "SN002");
        List<Hardware> found = List.of(hardware1, hardware2);

        when(hardwareRepository.findBySerialNumberIn(inputSerials)).thenReturn(found);

        List<HardwareResponseDTO> responses = hardwareService.findBySerialNumber(inputSerials);

        assertEquals(2, responses.size());
        assertEquals("SN001", responses.getFirst().serialNumber());
        verify(hardwareRepository).findBySerialNumberIn(inputSerials);
    }

    @Test
    void shouldThrowExceptionWhenSomeSerialsNotFoundInFindBySerialNumber() {

        List<String> inputSerials = List.of("SN001", "SN002");
        List<Hardware> foundOnlyOne = List.of(hardware1);

        when(hardwareRepository.findBySerialNumberIn(inputSerials)).thenReturn(foundOnlyOne);


        HardwareValidationException exception = assertThrows(HardwareValidationException.class, () ->
                hardwareService.findBySerialNumber(inputSerials)
        );

        assertTrue(exception.getMessage().contains("SN002"));
        verify(hardwareRepository).findBySerialNumberIn(inputSerials);
    }

    @Test
    void shouldThrowExceptionWhenSerialListIsEmptyOrNullInFindBySerialNumber() {

        assertThrows(HardwareValidationException.class, () ->
                hardwareService.findBySerialNumber(List.of())
        );

        assertThrows(HardwareValidationException.class, () ->
                hardwareService.findBySerialNumber(null)
        );

        verify(hardwareRepository, never()).findBySerialNumberIn(any());
    }

    @Test
    void shouldReturnHardwareByAvailableStatus() {
        when(hardwareRepository.findByStatus(HardwareStatus.AVAILABLE))
                .thenReturn(List.of(hardware1));

        List<HardwareResponseDTO> result = hardwareService.findByHardwareStatus(HardwareStatus.AVAILABLE);

        assertEquals(1, result.size());
        assertEquals("SN001", result.getFirst().serialNumber());
        verify(hardwareRepository).findByStatus(HardwareStatus.AVAILABLE);
    }

    @Test
    void shouldReturnHardwareByUnavailableStatus() {
        when(hardwareRepository.findByStatus(HardwareStatus.UNAVAILABLE))
                .thenReturn(List.of(hardware2));

        List<HardwareResponseDTO> result = hardwareService.findByHardwareStatus(HardwareStatus.UNAVAILABLE);

        assertEquals(1, result.size());
        assertEquals("SN002", result.getFirst().serialNumber());
        verify(hardwareRepository).findByStatus(HardwareStatus.UNAVAILABLE);
    }

    @Test
    void shouldReturnEmptyListIfNoHardwareWithGivenStatus() {
        when(hardwareRepository.findByStatus(HardwareStatus.MAINTENANCE))
                .thenReturn(Collections.emptyList());

        List<HardwareResponseDTO> result = hardwareService.findByHardwareStatus(HardwareStatus.MAINTENANCE);

        assertTrue(result.isEmpty());
        verify(hardwareRepository).findByStatus(HardwareStatus.MAINTENANCE);
    }

    @Test
    void shouldThrowExceptionForInvalidStatus() {
        HardwareStatus invalidStatus = null; // ou um valor que não seja tratado explicitamente

        HardwareStatusException exception = assertThrows(
                HardwareStatusException.class,
                () -> hardwareService.findByHardwareStatus(invalidStatus)
        );

        assertEquals("Hardware Status is invalid!", exception.getMessage());
        verify(hardwareRepository, never()).findByStatus(any());
    }
}