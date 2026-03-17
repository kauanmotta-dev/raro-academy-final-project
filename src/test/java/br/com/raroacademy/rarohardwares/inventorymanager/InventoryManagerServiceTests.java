package br.com.raroacademy.rarohardwares.inventorymanager;

import br.com.raroacademy.rarohardwares.domain.address.entity.Address;
import br.com.raroacademy.rarohardwares.domain.employee.entity.Employee;
import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.Hardware;
import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.HardwareStatus;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaremovement.entity.HardwareMovement;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwareshipment.identity.HardwareShipment;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.entity.HardwareTypes;
import br.com.raroacademy.rarohardwares.domain.hardware.requiredhardware.entity.RequiredHardware;
import br.com.raroacademy.rarohardwares.domain.inventorymanager.dto.InventoryManagerResponseDTO;
import br.com.raroacademy.rarohardwares.domain.inventorymanager.dto.InventoryStatisticsResponseDTO;
import br.com.raroacademy.rarohardwares.domain.inventorymanager.dto.PredictShippingTimeDTO;
import br.com.raroacademy.rarohardwares.exception.hardware.HardwareShipmentNotFoundException;
import br.com.raroacademy.rarohardwares.exception.hardware.HardwareTypeNotFoundException;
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

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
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

    private Employee createMockEmployeeWithRegion(String region) {
        Employee employee = new Employee();
        employee.setId(1L);
        employee.setName("Talos");
        Address address = new Address();
        address.setRegion(region);
        employee.setAddresses(List.of(address));
        return employee;
    }


    @Nested
    class CheckInventoryDemandTests {

        @Test
        void checkInventoryDemand_whenStockIsSufficient_shouldReturnEmptyList() {
            // (Arrange)
            HardwareTypes mouseType = createHardwareType(1L, "Mouse", 2);
            RequiredHardware requiredHardware = new RequiredHardware();
            requiredHardware.setHardwareTypes(mouseType);
            requiredHardware.setQuantityNeeded(3);

            List<Hardware> availableMouses = List.of(new Hardware(), new Hardware(), new Hardware(), new Hardware(), new Hardware()); // 5 mouses estarão "available"

            when(requiredHardwareRepository.findAll()).thenReturn(List.of(requiredHardware));
            when(hardwareTypesRepository.findById(1L)).thenReturn(Optional.of(mouseType));
            when(hardwareRepository.findByHardwareType_IdTypeAndStatus(1L, HardwareStatus.AVAILABLE)).thenReturn(availableMouses);

            // (Act)
            List<InventoryManagerResponseDTO> result = inventoryManagerService.checkInventoryDemand();

            // (Assert)
            assertTrue(result.isEmpty());
            verify(emailService, never()).notifyNeedForReplenishment(any());
        }

        @Test
        void checkInventoryDemand_whenStockIsInsufficient_shouldGenerateReplenishmentOrder() {
            // (Arrange)
            HardwareTypes keyboardType = createHardwareType(2L, "Keyboard", 5);
            RequiredHardware requiredHardware = new RequiredHardware();
            requiredHardware.setHardwareTypes(keyboardType);
            requiredHardware.setQuantityNeeded(10); // A demanda será por 10 teclados.

            List<Hardware> availableKeyboards = List.of(new Hardware(), new Hardware()); // Só tem 2 disponíveis, então deve faltar.

            when(requiredHardwareRepository.findAll()).thenReturn(List.of(requiredHardware));
            when(hardwareTypesRepository.findById(2L)).thenReturn(Optional.of(keyboardType));
            when(hardwareRepository.findByHardwareType_IdTypeAndStatus(2L, HardwareStatus.AVAILABLE)).thenReturn(availableKeyboards);
            doNothing().when(emailService).notifyNeedForReplenishment(any());

            // (Act)
            List<InventoryManagerResponseDTO> result = inventoryManagerService.checkInventoryDemand();

            // (Assert)
            assertEquals(1, result.size());
            InventoryManagerResponseDTO dto = result.get(0);
            assertEquals(2L, dto.typeId());
            assertEquals("Keyboard", dto.name());
            assertEquals(2, dto.availableAmount()); // Estoque disponível
            // Amount to buy = minStock - (available - needed) = 5 - (2 - 10) = 5 - (-8) = 13
            assertEquals(13, dto.amountToBuy());
            verify(emailService, times(1)).notifyNeedForReplenishment(any());
        }

        @Test
        void checkInventoryDemand_whenMinimumStockIsViolated_shouldGenerateReplenishmentOrder() {
            // (Arrange)
            HardwareTypes monitorType = createHardwareType(3L, "Monitor", 10);
            RequiredHardware requiredHardware = new RequiredHardware();
            requiredHardware.setHardwareTypes(monitorType);
            requiredHardware.setQuantityNeeded(5); // Need 5

            // O total disponível é 12, então depois de mandar 5 (a demanda), vão sobrar 7. Como o mínimo em estoque são 10, tem que disparar um alerta.
            List<Hardware> availableMonitors = Collections.nCopies(12, new Hardware());

            when(requiredHardwareRepository.findAll()).thenReturn(List.of(requiredHardware));
            when(hardwareTypesRepository.findById(3L)).thenReturn(Optional.of(monitorType));
            when(hardwareRepository.findByHardwareType_IdTypeAndStatus(3L, HardwareStatus.AVAILABLE)).thenReturn(availableMonitors);

            // (Act)
            List<InventoryManagerResponseDTO> result = inventoryManagerService.checkInventoryDemand();

            // (Assert)
            assertFalse(result.isEmpty());
            assertEquals(1, result.size());
            InventoryManagerResponseDTO dto = result.get(0);
            assertEquals(3L, dto.typeId());
            assertEquals(12, dto.availableAmount());
            assertEquals(3, dto.amountToBuy());
            verify(emailService, times(1)).notifyNeedForReplenishment(any());
        }

        @Nested
        class PredictShippingTimeTests {

            @Test
            void predictShippingTime_forOutboundShipment_shouldCalculateCorrectly() {
                // (Arrange)) - hardware indo para o colaborador
                Employee employee = createMockEmployeeWithRegion("Sul");
                // Tempo para equipamentos chegarem: 5 dias
                Hardware hardware = new Hardware();
                hardware.setStatus(HardwareStatus.AVAILABLE);
                // Tempo em trânsito ajustado para 2 dias
                HardwareMovement movement = new HardwareMovement();
                movement.setDateTimeRequest(LocalDate.now().minusDays(2));

                HardwareShipment shipment = new HardwareShipment();
                shipment.setEmployee(employee);
                shipment.setHardware(hardware);
                shipment.setHardwareMovement(movement);
                shipment.setHardwareShippingDate(null);

                when(hardwareShipmentRepository.findById(1L)).thenReturn(Optional.of(shipment));

                // (Act)
                PredictShippingTimeDTO result = inventoryManagerService.predictShippingTime(1L);

                // (Assert)
                // Cálculo: 5 (entrega para o Sul) - 2 (dias em trânsito) = 3 dias restantes
                assertEquals(3, result.shippingTime());
            }

            @Test
            void predictShippingTime_forInboundShipment_shouldCalculateCorrectlyInNordest() {
                // (Arrange) - hardware voltando para a empresa
                Employee employee = createMockEmployeeWithRegion("Nordeste"); // Tempo de viagem: 11 dias
                Hardware hardware = new Hardware();
                hardware.setStatus(HardwareStatus.AVAILABLE);

                HardwareShipment shipment = new HardwareShipment();
                shipment.setEmployee(employee);
                shipment.setHardware(hardware);
                shipment.setHardwareShippingDate(LocalDate.now().minusDays(4));

                when(hardwareShipmentRepository.findById(1L)).thenReturn(Optional.of(shipment));

                // (Act)
                PredictShippingTimeDTO result = inventoryManagerService.predictShippingTime(1L);

                // (Assert)
                // Tempo de entrega: 11 (transporte para Nordeste) - 4 (dias em trânsito) = 7
                assertEquals(7, result.shippingTime());
            }

            @Test
            void predictShippingTime_forInboundShipment_shouldCalculateCorrectlyInSudest() {
                // (Arrange) - hardware voltando para a empresa
                Employee employee = createMockEmployeeWithRegion("Sudeste"); // Tempo de viagem: 11 dias
                Hardware hardware = new Hardware();
                hardware.setStatus(HardwareStatus.AVAILABLE);

                HardwareShipment shipment = new HardwareShipment();
                shipment.setEmployee(employee);
                shipment.setHardware(hardware);
                shipment.setHardwareShippingDate(LocalDate.now().minusDays(4));

                when(hardwareShipmentRepository.findById(1L)).thenReturn(Optional.of(shipment));

                // (Act)
                PredictShippingTimeDTO result = inventoryManagerService.predictShippingTime(1L);

                // (Assert)
                // Tempo de entrega: 11 (transporte para Nordeste) - 4 (dias em trânsito) = 7
                assertEquals(2, result.shippingTime());
            }

            @Test
            void predictShippingTime_forInboundShipment_shouldCalculateCorrectlyInSul() {
                // (Arrange) - hardware voltando para a empresa
                Employee employee = createMockEmployeeWithRegion("Sul"); // Tempo de viagem: 11 dias
                Hardware hardware = new Hardware();
                hardware.setStatus(HardwareStatus.AVAILABLE);

                HardwareShipment shipment = new HardwareShipment();
                shipment.setEmployee(employee);
                shipment.setHardware(hardware);
                shipment.setHardwareShippingDate(LocalDate.now().minusDays(4));

                when(hardwareShipmentRepository.findById(1L)).thenReturn(Optional.of(shipment));

                // (Act)
                PredictShippingTimeDTO result = inventoryManagerService.predictShippingTime(1L);

                // (Assert)
                // Tempo de entrega: 11 (transporte para Nordeste) - 4 (dias em trânsito) = 7
                assertEquals(1, result.shippingTime());
            }

            @Test
            void predictShippingTime_forInboundShipment_shouldCalculateCorrectlyInCentroOeste() {
                // (Arrange) - hardware voltando para a empresa
                Employee employee = createMockEmployeeWithRegion("Centro-Oeste"); // Tempo de viagem: 11 dias
                Hardware hardware = new Hardware();
                hardware.setStatus(HardwareStatus.AVAILABLE);

                HardwareShipment shipment = new HardwareShipment();
                shipment.setEmployee(employee);
                shipment.setHardware(hardware);
                shipment.setHardwareShippingDate(LocalDate.now().minusDays(4));

                when(hardwareShipmentRepository.findById(1L)).thenReturn(Optional.of(shipment));

                // (Act)
                PredictShippingTimeDTO result = inventoryManagerService.predictShippingTime(1L);

                // (Assert)
                // Tempo de entrega: 11 (transporte para Nordeste) - 4 (dias em trânsito) = 7
                assertEquals(4, result.shippingTime());
            }

            @Test
            void predictShippingTime_forInboundShipment_shouldCalculateCorrectlyInNorte() {
                // (Arrange) - hardware voltando para a empresa
                Employee employee = createMockEmployeeWithRegion("Norte"); // Tempo de viagem: 11 dias
                Hardware hardware = new Hardware();
                hardware.setStatus(HardwareStatus.AVAILABLE);

                HardwareShipment shipment = new HardwareShipment();
                shipment.setEmployee(employee);
                shipment.setHardware(hardware);
                shipment.setHardwareShippingDate(LocalDate.now().minusDays(4));

                when(hardwareShipmentRepository.findById(1L)).thenReturn(Optional.of(shipment));

                // (Act)
                PredictShippingTimeDTO result = inventoryManagerService.predictShippingTime(1L);

                // (Assert)
                // Tempo de entrega: 11 (transporte para Nordeste) - 4 (dias em trânsito) = 7
                assertEquals(10, result.shippingTime());
            }

            @Test
            void predictShippingTime_forOutboundShipmentWithSecurityCertification_shouldAddExtraDays() {
                // (Arrange) - hardware indo para colaborador, mas sujeito a processo de homologação
                Employee employee = createMockEmployeeWithRegion("Norte");
                // Tempo de transporte de 14 dias
                Hardware hardware = new Hardware();
                // O processo de homologação deve adicionar 5 dias ao tempo de entrega
                hardware.setStatus(HardwareStatus.UNDERGOING_SECURITY_CERTIFICATION);

                HardwareMovement movement = new HardwareMovement();
                movement.setDateTimeRequest(LocalDate.now().minusDays(3));

                HardwareShipment shipment = new HardwareShipment();
                shipment.setEmployee(employee);
                shipment.setHardware(hardware);
                shipment.setHardwareMovement(movement);
                shipment.setHardwareShippingDate(null);

                when(hardwareShipmentRepository.findById(1L)).thenReturn(Optional.of(shipment));

                // (Act)
                PredictShippingTimeDTO result = inventoryManagerService.predictShippingTime(1L);

                // (Assert)
                // Tempo de entrega: 14 (transporte para o Norte) + 5 (processo de homologar máquina) - 3 (dias em trânsito) = 16 dias restantes
                assertEquals(16, result.shippingTime());
            }

            @Test
            void predictShippingTime_whenShipmentNotFound_shouldThrowException() {
                // (Arrange)
                when(hardwareShipmentRepository.findById(99L)).thenReturn(Optional.empty());

                // (Act + Assert)
                assertThrows(HardwareShipmentNotFoundException.class, () -> {
                    inventoryManagerService.predictShippingTime(99L);
                });
            }
        }

        @Nested
        class GetHardwareStatisticsTests {

            @Test
            void getHardwareStatistics_whenDataExists_shouldCalculateCorrectly() {
                // (Arrange)
                Long hardwareTypeId = 1L;
                HardwareTypes mouseType = createHardwareType(hardwareTypeId, "Mouse", 10);
                when(hardwareTypesRepository.findById(hardwareTypeId)).thenReturn(Optional.of(mouseType));

                // Simula 3 hardwares comprados nos últimos 6 meses de diferentes regiões.
                // Tempo de reposição médio esperado: ((2 hardwares * 5 dias) + (1 hardware * 6 dias)) / 3 hardwares = 16 / 3 = 5.33 dias
                Hardware h1_sul = new Hardware();
                h1_sul.setSupplierRegion("Sul");
                Hardware h2_sul = new Hardware();
                h2_sul.setSupplierRegion("Sul");
                Hardware h3_sudeste = new Hardware();
                h3_sudeste.setSupplierRegion("Sudeste");
                List<Hardware> recentPurchases = List.of(h1_sul, h2_sul, h3_sudeste);

                when(hardwareRepository.findByPurchaseDateAfterAndHardwareType(any(LocalDate.class), eq(mouseType)))
                        .thenReturn(recentPurchases);

                // Simula uma demanda de 12 envios nos últimos 6 meses, dando uma média de 2 envios por mês, com um estoque atual de 20 unidades.
                // Tempo de consumo médio esperado: 20 (estoque) / 2 (consumo/mês) = 10 meses de duração para o estoque atual desse tipo de hardware.
                List<HardwareShipment> recentShipments = Collections.nCopies(12, new HardwareShipment());
                when(hardwareShipmentRepository.findShipmentsForAverageStockConsumption(any(LocalDate.class), eq(mouseType)))
                        .thenReturn(recentShipments);
                when(hardwareRepository.countByHardwareType_IdTypeAndStatusIn(hardwareTypeId, List.of(HardwareStatus.AVAILABLE)))
                        .thenReturn(20L);

                // Simula 2 hardwares defeituosos (i.e. com o status "DAMAGED" ou "MAINTENANCE") para um estoque com 50 unidades que pertencem a esse tipo.
                // Cálculo esperado: 2 (defeituosos) / 50 (total) = 0.04 (ou 4%).
                when(hardwareRepository.countByHardwareType_IdTypeAndStatusIn(hardwareTypeId, List.of(HardwareStatus.DAMAGED, HardwareStatus.MAINTENANCE)))
                        .thenReturn(2L);
                when(hardwareRepository.countByHardwareType_IdType(hardwareTypeId)).thenReturn(50L);

                // (Act)
                InventoryStatisticsResponseDTO result = inventoryManagerService.getHardwareStatistics(hardwareTypeId);

                // (Assert)
                assertNotNull(result);
                assertEquals("Mouse", result.hardwareTypeName());

                assertEquals(16.0 / 3.0, result.averageRestockTimeInDays(), 0.01);
                assertEquals(10.0, result.averageStockConsumptionTimeInDays(), 0.01);
                assertEquals(0.04, result.defectiveRatePercentage(), 0.01);

                assertNotNull(result.averageShippingTimeByRegionInDays());
                assertEquals(5, result.averageShippingTimeByRegionInDays().get("Sul"));
                assertEquals(14, result.averageShippingTimeByRegionInDays().get("Norte"));
            }

            @Test
            void getHardwareStatistics_whenPreviousDataNonExistent_shouldReturnZeros() {
                // (Arrange)
                Long hardwareTypeId = 2L;
                HardwareTypes keyboardType = createHardwareType(hardwareTypeId, "Keyboard", 5);
                when(hardwareTypesRepository.findById(hardwareTypeId)).thenReturn(Optional.of(keyboardType));

                when(hardwareRepository.findByPurchaseDateAfterAndHardwareType(any(LocalDate.class), eq(keyboardType)))
                        .thenReturn(Collections.emptyList());
                when(hardwareShipmentRepository.findShipmentsForAverageStockConsumption(any(LocalDate.class), eq(keyboardType)))
                        .thenReturn(Collections.emptyList());
                when(hardwareRepository.countByHardwareType_IdType(hardwareTypeId)).thenReturn(0L);

                // (Act)
                InventoryStatisticsResponseDTO result = inventoryManagerService.getHardwareStatistics(hardwareTypeId);

                // (Assert)
                // O méto.do deve ser robusto e não falhar, retornando 0.0 para as métricas.
                // Nota: A implementação original de avgRestockTime poderia lançar uma exceção ou retornar NaN/Infinity
                // se a lista de compras for vazia. Uma implementação robusta retornaria 0.0.
                // O teste é escrito assumindo que a implementação é robusta.
                assertEquals("Keyboard", result.hardwareTypeName());
                assertEquals(0.0, result.averageRestockTimeInDays(), "Tempo médio de reposição deve ser 0 se não houver compras.");
                assertEquals(0.0, result.averageStockConsumptionTimeInDays(), "Tempo de consumo do estoque deve ser 0 se não houver envios (ou seja, sem demanda).");
                assertEquals(0.0, result.defectiveRatePercentage(), "Taxa de defeito deve ser 0 se não houver hardwares.");
            }

            @Test
            @DisplayName("Should throw HardwareTypeNotFoundException when type ID does not exist")
            void getHardwareStatistics_whenTypeNotFound_shouldThrowException() {
                // (Arrange)
                Long nonExistentId = 99L;
                when(hardwareTypesRepository.findById(nonExistentId)).thenReturn(Optional.empty());

                // (Act + Assert)
                HardwareTypeNotFoundException exception = assertThrows(HardwareTypeNotFoundException.class, () -> {
                    inventoryManagerService.getHardwareStatistics(nonExistentId);
                });

                assertEquals("No Hardware type match found for the given ID.", exception.getMessage());
            }
        }
    }
}



