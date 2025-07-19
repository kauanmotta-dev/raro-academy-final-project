package br.com.raroacademy.rarohardwares.inventorymanager;

import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.Hardware;
import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.HardwareStatus;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.entity.HardwareTypes;
import br.com.raroacademy.rarohardwares.domain.hardware.requiredhardware.entity.RequiredHardware;
import br.com.raroacademy.rarohardwares.domain.inventorymanager.dto.InventoryManagerResponseDTO;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareRepository;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareShipmentRepository;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareTypesRepository;
import br.com.raroacademy.rarohardwares.repository.hardware.RequiredHardwareRepository;
import br.com.raroacademy.rarohardwares.service.email.EmailService;
import br.com.raroacademy.rarohardwares.service.hardware.HardwareTypesService;
import br.com.raroacademy.rarohardwares.service.inventorymanager.InventoryManagerService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryManagerServiceTests {

    @InjectMocks
    private InventoryManagerService inventoryManagerService;

    @Mock
    private HardwareTypesService hardwareTypesService;
    @Mock
    private HardwareTypesRepository hardwareTypesRepository;
    @Mock
    private RequiredHardwareRepository requiredHardwareRepository;
    @Mock
    private HardwareRepository hardwareRepository;
    @Mock
    private HardwareShipmentRepository hardwareShipmentRepository;
    @Mock
    private EmailService emailService;

    private HardwareTypes createHardwareType(Long id, String name, int minStock) {
        HardwareTypes type = new HardwareTypes();
        type.setIdType(id);
        type.setName(name);
        type.setMinimumStock(minStock);
        return type;
    }


    @Nested
    class CheckInventoryDemandTests {

        @Test
        @DisplayName("Should return empty list and not send email when stock is sufficient and respects minimum")
        void checkInventoryDemand_whenStockIsSufficient_shouldReturnEmptyList() {
            // (Arrange)
            HardwareTypes mouseType = createHardwareType(1L, "Mouse", 2);
            RequiredHardware requiredHardware = new RequiredHardware();
            requiredHardware.setIdHardwareTypes(mouseType);
            requiredHardware.setQuantityNeeded(3);

            List<Hardware> availableMouses = List.of(new Hardware(), new Hardware(), new Hardware(), new Hardware(), new Hardware()); // 5 mouses estarão "available"

            when(requiredHardwareRepository.findAll()).thenReturn(List.of(requiredHardware));
            when(hardwareTypesRepository.findById(1L)).thenReturn(Optional.of(mouseType));
            when(hardwareRepository.findByIdType_IdTypeAndStatus(1L, HardwareStatus.AVAILABLE)).thenReturn(availableMouses);

            // (Act)
            List<InventoryManagerResponseDTO> result = inventoryManagerService.checkInventoryDemand();

            // (Assert)
            assertTrue(result.isEmpty());
            verify(emailService, never()).notifyNeedForReplenishment(any());
        }


    }
}
