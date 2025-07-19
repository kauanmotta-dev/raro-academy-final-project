package br.com.raroacademy.rarohardwares.hardware;

import br.com.raroacademy.rarohardwares.domain.employee.entity.Employee;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.entity.HardwareTypes;
import br.com.raroacademy.rarohardwares.domain.hardware.requiredhardware.dto.RequiredHardwareMapper;
import br.com.raroacademy.rarohardwares.domain.hardware.requiredhardware.dto.RequiredHardwareRequestDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.requiredhardware.dto.RequiredHardwareResponseDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.requiredhardware.entity.RequiredHardware;
import br.com.raroacademy.rarohardwares.exceptions.hardware.RequiredHardwareNotFoundException;
import br.com.raroacademy.rarohardwares.repository.hardware.RequiredHardwareRepository;
import br.com.raroacademy.rarohardwares.service.hardware.RequiredHardwareService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RequiredHardwareServiceTest {

    @Mock
    private RequiredHardwareRepository requiredHardwareRepository;

    @Mock
    private RequiredHardwareMapper requiredHardwareMapper;

    @InjectMocks
    private RequiredHardwareService requiredHardwareService;

    // Dados de teste
    private RequiredHardwareRequestDTO requestDTO;
    private RequiredHardware hardwareEntity;
    private RequiredHardwareResponseDTO responseDTO;

    // Constantes para os dados
    private final Long HARDWARE_ID = 1L;
    private final Long EMPLOYEE_ID = 10L;
    private final Long TYPE_ID = 5L;
    private final Integer QUANTITY = 2;

    @BeforeEach
    void setUp() {
        Employee employee = new Employee();
        employee.setId(EMPLOYEE_ID);

        HardwareTypes hardwareType = new HardwareTypes();
        hardwareType.setIdType(TYPE_ID);

        requestDTO = new RequiredHardwareRequestDTO(EMPLOYEE_ID, TYPE_ID, QUANTITY);

        hardwareEntity = new RequiredHardware();
        hardwareEntity.setIdRequiredHardware(HARDWARE_ID);
        hardwareEntity.setIdEmployee(employee); // <-- Objeto, não Long
        hardwareEntity.setIdHardwareTypes(hardwareType); // <-- Objeto, não Long
        hardwareEntity.setQuantityNeeded(QUANTITY);

        responseDTO = new RequiredHardwareResponseDTO(HARDWARE_ID, EMPLOYEE_ID, TYPE_ID, QUANTITY);
    }

    @Test
    void createRequiredHardware_withValidData_shouldReturnResponseDTO() {
        // (Arrange)
        when(requiredHardwareMapper.requestDTOToRequiredHardware(requestDTO)).thenReturn(hardwareEntity);
        when(requiredHardwareRepository.save(hardwareEntity)).thenReturn(hardwareEntity);
        when(requiredHardwareMapper.requiredHardwareToResponseDTO(hardwareEntity)).thenReturn(responseDTO);

        // (Act)
        RequiredHardwareResponseDTO result = requiredHardwareService.createRequiredHardware(requestDTO);

        // (Assert)
        assertNotNull(result);
        assertEquals(responseDTO, result);
        verify(requiredHardwareMapper).requestDTOToRequiredHardware(requestDTO);
        verify(requiredHardwareRepository).save(hardwareEntity);
        verify(requiredHardwareMapper).requiredHardwareToResponseDTO(hardwareEntity);
    }
    @Test
    void findRequiredHardwareById_withExistingId_shouldReturnResponseDTO() {
        // (Arrange)
        when(requiredHardwareRepository.findById(HARDWARE_ID)).thenReturn(Optional.of(hardwareEntity));
        when(requiredHardwareMapper.requiredHardwareToResponseDTO(hardwareEntity)).thenReturn(responseDTO);

        // (Act)
        RequiredHardwareResponseDTO result = requiredHardwareService.findRequiredHardwareById(HARDWARE_ID);

        // (Assert)
        assertNotNull(result);
        assertEquals(EMPLOYEE_ID, result.idEmployee());
        assertEquals(TYPE_ID, result.idType());
        verify(requiredHardwareRepository).findById(HARDWARE_ID);
    }

    @Test
    void updateRequiredHardware_withExistingId_shouldReturnUpdatedResponseDTO() {
        // (Arrange)
        Integer updatedQuantity = 5;
        RequiredHardwareRequestDTO updateRequest = new RequiredHardwareRequestDTO(EMPLOYEE_ID, TYPE_ID, updatedQuantity);

        RequiredHardware entityFromUpdateRequest = new RequiredHardware();
        entityFromUpdateRequest.setIdEmployee(hardwareEntity.getIdEmployee());
        entityFromUpdateRequest.setIdHardwareTypes(hardwareEntity.getIdHardwareTypes());
        entityFromUpdateRequest.setQuantityNeeded(updatedQuantity);

        RequiredHardware finalUpdatedEntity = new RequiredHardware(HARDWARE_ID, updatedQuantity, hardwareEntity.getIdEmployee(), hardwareEntity.getIdHardwareTypes());
        RequiredHardwareResponseDTO updatedResponse = new RequiredHardwareResponseDTO(HARDWARE_ID, EMPLOYEE_ID, TYPE_ID, updatedQuantity);

        when(requiredHardwareRepository.findById(HARDWARE_ID)).thenReturn(Optional.of(hardwareEntity));
        when(requiredHardwareMapper.requestDTOToRequiredHardware(updateRequest)).thenReturn(entityFromUpdateRequest);
        when(requiredHardwareRepository.save(any(RequiredHardware.class))).thenReturn(finalUpdatedEntity);
        when(requiredHardwareMapper.requiredHardwareToResponseDTO(finalUpdatedEntity)).thenReturn(updatedResponse);

        // (Act)
        RequiredHardwareResponseDTO result = requiredHardwareService.updateRequiredHardware(HARDWARE_ID, updateRequest);

        // (Assert)
        assertNotNull(result);
        assertEquals(updatedQuantity, result.quantityNeeded());
        assertEquals(updatedResponse, result);

        verify(requiredHardwareRepository).findById(HARDWARE_ID);
        verify(requiredHardwareRepository).save(any(RequiredHardware.class));
    }


    @Test
    void findRequiredHardwareById_withNonExistentId_shouldThrowException() {
        Long nonExistentId = 99L;
        when(requiredHardwareRepository.findById(nonExistentId)).thenReturn(Optional.empty());
        assertThrows(RequiredHardwareNotFoundException.class, () -> requiredHardwareService.findRequiredHardwareById(nonExistentId));
    }

    @Test
    @DisplayName("Deve deletar um RequiredHardware com sucesso")
    void deleteRequiredHardware_withValidId_shouldCallRepositoryDelete() {
        Long idToDelete = 1L;
        doNothing().when(requiredHardwareRepository).deleteById(idToDelete);
        requiredHardwareService.deleteRequiredHardware(idToDelete);
        verify(requiredHardwareRepository, times(1)).deleteById(idToDelete);
    }
}