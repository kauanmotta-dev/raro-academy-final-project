package br.com.raroacademy.rarohardwares.hardware;

import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.dto.HardwareTypesRequestDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.dto.HardwareTypesResponseDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.entity.HardwareTypes;
import br.com.raroacademy.rarohardwares.exceptions.hardware.HardwareTypeNotFoundException;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareRepository;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareTypesRepository;
import br.com.raroacademy.rarohardwares.service.hardware.HardwareTypesService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HardwareTypesServiceTest {

    @Mock
    private HardwareTypesRepository hardwareTypesRepository;

    @Mock
    private HardwareRepository hardwareRepository;

    @InjectMocks
    private HardwareTypesService hardwareTypesService;

    private HardwareTypesRequestDTO requestDTO;
    private HardwareTypes hardwareTypeEntity;

    @BeforeEach
    void setUp() {
        requestDTO = new HardwareTypesRequestDTO("Monitor", 10);

        hardwareTypeEntity = new HardwareTypes();
        hardwareTypeEntity.setIdType(1L);
        hardwareTypeEntity.setName("Monitor");
        hardwareTypeEntity.setMinimumStock(10);
    }


    @Test
    void whenCreateHardwareType_thenShouldReturnCreatedHardwareTypeDTO() {
        // (Arrange)
        when(hardwareTypesRepository.save(any(HardwareTypes.class))).thenReturn(hardwareTypeEntity);

        // (Act)
        HardwareTypesResponseDTO response = hardwareTypesService.createHardwareType(requestDTO);

        // (Assert)
        assertNotNull(response);
        assertEquals(hardwareTypeEntity.getIdType(), response.id());
        assertEquals(hardwareTypeEntity.getName(), response.name());
        assertEquals(hardwareTypeEntity.getMinimumStock(), response.minimumStock());
        verify(hardwareTypesRepository, times(1)).save(any(HardwareTypes.class));
    }

    @Test
    void whenFindHardwareTypeById_withExistingId_thenShouldReturnHardwareTypeDTO() {
        // (Arrange)
        Long existingId = 1L;
        when(hardwareTypesRepository.findById(existingId)).thenReturn(Optional.of(hardwareTypeEntity));

        // (Act)
        HardwareTypesResponseDTO response = hardwareTypesService.findHardwareTypeById(existingId);

        // (Assert)
        assertNotNull(response);
        assertEquals(existingId, response.id());
        assertEquals(hardwareTypeEntity.getName(), response.name());
        assertEquals(hardwareTypeEntity.getMinimumStock(), response.minimumStock());
        verify(hardwareTypesRepository, times(1)).findById(existingId);
    }

    @Test
    void whenFindHardwareTypeById_withNonExistingId_thenShouldThrowException() {
        // (Arrange)
        Long nonExistingId = 99L;
        when(hardwareTypesRepository.findById(nonExistingId)).thenReturn(Optional.empty());

        // (Act + Assert)
        HardwareTypeNotFoundException thrownException = assertThrows(
                HardwareTypeNotFoundException.class,
                () -> hardwareTypesService.findHardwareTypeById(nonExistingId)
        );

        assertEquals("The informed Hardware Type ID does not exist", thrownException.getMessage());
        verify(hardwareTypesRepository, times(1)).findById(nonExistingId);
    }

    @Test
    void whenDeleteHardwareType_thenShouldCallRepositoryDeleteById() {
        // (Arrange)
        Long idToDelete = 1L;
        doNothing().when(hardwareTypesRepository).deleteById(idToDelete);

        // (Act)
        hardwareTypesService.deleteHardwareType(idToDelete);

        // (Assert)
        verify(hardwareTypesRepository, times(1)).deleteById(idToDelete);
    }

    @Test
    void whenUpdateHardwareType_withExistingId_thenShouldReturnUpdatedDTO() {
        // (Arrange)
        Long existingId = 1L;
        HardwareTypesRequestDTO updateRequest = new HardwareTypesRequestDTO("Mouse Gamer", 25);

        HardwareTypes updatedEntity = new HardwareTypes();
        updatedEntity.setIdType(existingId);
        updatedEntity.setName(updateRequest.name());
        updatedEntity.setMinimumStock(updateRequest.minimumStock());

        when(hardwareTypesRepository.findById(existingId)).thenReturn(Optional.of(hardwareTypeEntity));
        when(hardwareTypesRepository.save(any(HardwareTypes.class))).thenReturn(updatedEntity);

        // (Act)
        HardwareTypesResponseDTO response = hardwareTypesService.updateHardwareTypeById(existingId, updateRequest);

        // (Assert)
        assertNotNull(response);
        assertEquals(existingId, response.id());
        assertEquals("Mouse Gamer", response.name());
        assertEquals(25, response.minimumStock());
        verify(hardwareTypesRepository, times(1)).findById(existingId);
        verify(hardwareTypesRepository, times(1)).save(any(HardwareTypes.class));
    }

    @Test
    void whenUpdateHardwareType_withNonExistingId_thenShouldThrowException() {
        // (Arrange)
        Long nonExistingId = 99L;
        when(hardwareTypesRepository.findById(nonExistingId)).thenReturn(Optional.empty());

        // (Act + Assert)
        assertThrows(HardwareTypeNotFoundException.class, () -> {
            hardwareTypesService.updateHardwareTypeById(nonExistingId, requestDTO);
        });

        verify(hardwareTypesRepository, times(1)).findById(nonExistingId);
        verify(hardwareTypesRepository, never()).save(any()); // Garante que o 'save' nunca seja chamado
    }
}