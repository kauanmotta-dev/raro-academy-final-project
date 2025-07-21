package br.com.raroacademy.rarohardwares.hardware;

import br.com.raroacademy.rarohardwares.domain.employee.entity.Employee;
import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.Hardware;
import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.HardwareStatus;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaremovement.entity.HardwareMovement;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwareshipment.dto.HardwareShipmentResponseDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwareshipment.identity.HardwareShipment;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwareshipment.mapper.HardwareShipmentMapper;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.entity.HardwareTypes;
import br.com.raroacademy.rarohardwares.domain.hardware.requiredhardware.entity.RequiredHardware;
import br.com.raroacademy.rarohardwares.exception.hardware.HardwareShipmentNotFoundException;
import br.com.raroacademy.rarohardwares.exception.hardware.InvalidDateException;
import br.com.raroacademy.rarohardwares.repository.employee.EmployeeRepository;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareMovementRepository;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareRepository;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareShipmentRepository;
import br.com.raroacademy.rarohardwares.service.hardware.HardwareShipmentService;
import br.com.raroacademy.rarohardwares.service.hardware.HardwareTypesService;
import br.com.raroacademy.rarohardwares.service.hardware.RequiredHardwareService;
import br.com.raroacademy.rarohardwares.service.inventorymanager.InventoryManagerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Method;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class HardwareShipmentServiceTest {

    @InjectMocks
    private HardwareShipmentService hardwareShipmentService;

    @Mock
    private HardwareShipmentRepository hardwareShipmentRepository;

    @Mock
    private HardwareRepository hardwareRepository;

    @Mock
    private HardwareMovementRepository hardwareMovementRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private HardwareShipmentMapper mapper;

    @Mock
    private HardwareTypesService hardwareTypesService;

    @Mock
    private InventoryManagerService inventoryManagerService;

    @Mock
    private RequiredHardwareService requiredHardwareService;

    private Employee employee;
    private Hardware hardware1, hardware2;
    private HardwareMovement hardwareMovement;
    private HardwareShipment shipment1, shipment2;

    @BeforeEach
    void setup() {

        employee = new Employee();
        employee.setId(7L);
        employee.setCpf("999.999.999-99");
        employee.setName("Employee");
        employee.setContractTermination(null);

        hardware1 = new Hardware();
        hardware1.setSerialNumber("1A000X");

        hardware2 = new Hardware();
        hardware2.setSerialNumber("7BWX8000Y");

        hardwareMovement = new HardwareMovement();
        hardwareMovement.setId(74L);

        shipment1 = new HardwareShipment();
        shipment1.setId(1L);
        shipment1.setEmployee(employee);
        shipment1.setHardware(hardware1);
        shipment1.setHardwareMovement(hardwareMovement);

        shipment2 = new HardwareShipment();
        shipment2.setId(2L);
        shipment2.setEmployee(employee);
        shipment2.setHardware(hardware2);
        shipment2.setHardwareMovement(hardwareMovement);

        lenient().when(mapper.toResponseDTO(any(HardwareShipment.class))).thenAnswer(invocation -> {
            HardwareShipment shipment = invocation.getArgument(0);
            return new HardwareShipmentResponseDTO(
                    shipment.getId(),
                    shipment.getEmployee().getId(),
                    shipment.getHardware().getSerialNumber(),
                    shipment.getHardwareMovement().getId(),
                    shipment.getHardwareShippingDate(),
                    shipment.getHardwareEmployeeReceivedDate(),
                    shipment.getHardwareReturnDate(),
                    shipment.getObservation()
            );
        });
    }

    @Test
    void shouldRegisterHardwareMovement() throws Exception {

        hardwareMovement.setEmployee(employee);
        hardwareMovement.setHardware(List.of(hardware1, hardware2));
        hardwareMovement.setObservation("Teste com reflection");

        when(hardwareShipmentRepository.save(any(HardwareShipment.class)))
                .thenAnswer(invocation -> {
                    HardwareShipment s = invocation.getArgument(0);
                    if (s.getHardware().equals(hardware1)) s.setId(1L);
                    if (s.getHardware().equals(hardware2)) s.setId(2L);
                    return s;
                });

        Method method = HardwareShipmentService.class.getDeclaredMethod("registerHardwareMovement", HardwareMovement.class);
        method.setAccessible(true);

        @SuppressWarnings("unchecked")
        List<HardwareShipmentResponseDTO> responseDTOList =
                (List<HardwareShipmentResponseDTO>) method.invoke(hardwareShipmentService, new Object[]{hardwareMovement});

        HardwareShipmentResponseDTO responseDTO1 = responseDTOList.get(0);
        HardwareShipmentResponseDTO responseDTO2 = responseDTOList.get(1);

        assertNotNull(responseDTOList);
        assertFalse(responseDTOList.isEmpty());

        assertNotNull(responseDTO1);
        assertEquals(7L, responseDTO1.employeeId());
        assertEquals(74L, responseDTO1.hardwareMovement());
        assertEquals("1A000X", responseDTO1.hardwareSerialNumber());

        assertNotNull(responseDTO2);
        assertEquals(7L, responseDTO2.employeeId());
        assertEquals(74L, responseDTO2.hardwareMovement());
        assertEquals("7BWX8000Y", responseDTO2.hardwareSerialNumber());
    }

    @Test
    void shouldMarkAsHardwareShipmentReceived(){

        HardwareTypes hardwareType = new HardwareTypes();
        hardwareType.setIdType(1L);

        hardware1.setHardwareType(hardwareType);
        hardware2.setHardwareType(hardwareType);

        hardwareMovement.setHardware(List.of(hardware1, hardware2));

        hardwareMovement.setEmployee(employee);

        shipment1.setHardwareShippingDate(LocalDate.of(2025, 7, 10));
        shipment2.setHardwareShippingDate(LocalDate.of(2025, 7, 10));

        List<HardwareShipment> shipments = List.of(shipment1, shipment2);

        when(hardwareMovementRepository.findById(hardwareMovement.getId()))
                .thenReturn(Optional.of(hardwareMovement));

        when(hardwareShipmentRepository.findByHardwareMovement_Id(hardwareMovement.getId()))
                .thenReturn(shipments);

        doNothing().when(requiredHardwareService).deleteRequiredHardware(anyLong());

        hardwareShipmentService.markAsHardwareShipmentEmployeeReceived(hardwareMovement.getId());

        assertEquals(LocalDate.now(), shipments.get(0).getHardwareEmployeeReceivedDate());
        assertNotNull(shipments.get(0).getHardwareEmployeeReceivedDate());
        assertEquals(LocalDate.now(), shipments.get(1).getHardwareEmployeeReceivedDate());
        assertNotNull(shipments.get(1).getHardwareEmployeeReceivedDate());
    }

    @Test
    void MarkAsHardwareShipmentReceivedShouldThrowHardwareMovementNotFoundException(){

        when(hardwareShipmentRepository.findByHardwareMovement_Id(hardwareMovement.getId()))
                .thenReturn(Collections.emptyList());

        assertThrows(HardwareShipmentNotFoundException.class, () ->
            hardwareShipmentService.markAsHardwareShipmentEmployeeReceived(hardwareMovement.getId()));
    }

    @Test
    void MarkAsHardwareShipmentReceivedShouldThrowInvalidDateException(){

        shipment1.setHardwareShippingDate(LocalDate.now().plusDays(1));

        shipment2.setHardwareShippingDate(LocalDate.now().plusDays(1));

        List<HardwareShipment> shipments = List.of(shipment1, shipment2);

        when(hardwareShipmentRepository.findByHardwareMovement_Id(hardwareMovement.getId())).thenReturn(shipments);

        assertThrows(InvalidDateException.class,
                () -> hardwareShipmentService.markAsHardwareShipmentEmployeeReceived(hardwareMovement.getId()));
    }


    @Test
    void shouldMarkAsHardwareShipmentReturned(){

        shipment1.setHardwareEmployeeReceivedDate(LocalDate.of(2025, 7, 10));

        shipment2.setHardwareEmployeeReceivedDate(LocalDate.of(2025, 7, 10));

        List<HardwareShipment> shipments = List.of(shipment1, shipment2);

        when(hardwareShipmentRepository.findByHardwareMovement_Id(hardwareMovement.getId())).thenReturn(shipments);

        hardwareShipmentService.markAsHardwareShipmentReturned(hardwareMovement.getId());

        assertEquals(LocalDate.now(), shipments.get(0).getHardwareReturnDate());
        assertNotNull(shipments.get(0).getHardwareReturnDate());
        assertEquals(LocalDate.now(), shipments.get(1).getHardwareReturnDate());
        assertNotNull(shipments.get(1).getHardwareReturnDate());
    }

    @Test
    void MarkAsHardwareShipmentReturnedShouldThrowHardwareMovementNotFoundException(){

        when(hardwareShipmentRepository.findByHardwareMovement_Id(hardwareMovement.getId()))
                .thenReturn(Collections.emptyList());

        assertThrows(HardwareShipmentNotFoundException.class,
                () -> hardwareShipmentService.markAsHardwareShipmentReturned(hardwareMovement.getId()));
    }

    @Test
    void MarkAsHardwareShipmentReturnedShouldThrowInvalidDateException(){

        shipment1.setHardwareEmployeeReceivedDate(LocalDate.now().plusDays(1));

        shipment2.setHardwareEmployeeReceivedDate(LocalDate.now().plusDays(1));

        List<HardwareShipment> shipments = List.of(shipment1, shipment2);

        when(hardwareShipmentRepository.findByHardwareMovement_Id(hardwareMovement.getId())).thenReturn(shipments);

        assertThrows(InvalidDateException.class,
                () -> hardwareShipmentService.markAsHardwareShipmentReturned(hardwareMovement.getId()));
    }

    @Test
    void shouldGetHardwareShipmentByHardwareMovementId(){

        List<HardwareShipment> shipments = List.of(shipment1, shipment2);

        when(hardwareShipmentRepository.findByHardwareMovement_Id(hardwareMovement.getId())).thenReturn(shipments);

        List<HardwareShipmentResponseDTO> hardwareShipments = hardwareShipmentService.getHardwareShipmentByHardwareMovementId(hardwareMovement.getId());

        assertEquals(2, hardwareShipments.size());

        assertEquals(shipments.get(0).getHardware().getSerialNumber(), hardwareShipments.get(0).hardwareSerialNumber());
        assertEquals(shipments.get(1).getHardware().getSerialNumber(), hardwareShipments.get(1).hardwareSerialNumber());
        assertEquals(shipments.get(0).getEmployee().getId(), hardwareShipments.get(0).employeeId());
        assertEquals(shipments.get(1).getEmployee().getId(), hardwareShipments.get(1).employeeId());
    }

    @Test
    void getHardwareShipmentByHardwareMovementIdShouldThrowHardwareShipmentNotFoundException(){

        when(hardwareShipmentRepository.findByHardwareMovement_Id(hardwareMovement.getId()))
                .thenReturn(Collections.emptyList());

        assertThrows(HardwareShipmentNotFoundException.class,
                () -> hardwareShipmentService.getHardwareShipmentByHardwareMovementId(hardwareMovement.getId()));
    }

    @Test
    void shouldListAllShipment(){

        List<HardwareShipment> shipmentList = List.of(shipment1, shipment2);

        when(hardwareShipmentRepository.findAll()).thenReturn(shipmentList);

        List<HardwareShipmentResponseDTO> listTest = hardwareShipmentService.listAllShipment();

        assertEquals(2, listTest.size());
        assertEquals(shipment1.getHardware().getSerialNumber(), listTest.get(0).hardwareSerialNumber());
        assertEquals(shipment1.getEmployee().getId(), listTest.get(0).employeeId());
        assertEquals(shipment1.getHardwareMovement().getId(), listTest.get(0).hardwareMovement());
        assertEquals(shipment2.getHardware().getSerialNumber(), listTest.get(1).hardwareSerialNumber());
        assertEquals(shipment2.getEmployee().getId(), listTest.get(1).employeeId());
        assertEquals(shipment2.getHardwareMovement().getId(), listTest.get(1).hardwareMovement());

    }

    @Test
    void shouldListAllShipmentNull(){

        when(hardwareShipmentRepository.findAll()).thenReturn(Collections.emptyList());

        List<HardwareShipmentResponseDTO> listDTO = hardwareShipmentService.listAllShipment();

        assertTrue(listDTO.isEmpty());
    }

    @Test
    void shouldMarkShipmentAsReturnedSuccessfully() {
        shipment1.setHardwareEmployeeReceivedDate(LocalDate.now().minusDays(1));
        shipment2.setHardwareEmployeeReceivedDate(LocalDate.now().minusDays(2));

        when(hardwareShipmentRepository.findByHardwareMovement_Id(hardwareMovement.getId()))
                .thenReturn(List.of(shipment1, shipment2));

        hardwareShipmentService.markAsHardwareShipmentReturned(hardwareMovement.getId());

        assertNotNull(shipment1.getHardwareReturnDate());
        assertNotNull(shipment2.getHardwareReturnDate());
        verify(hardwareShipmentRepository).saveAll(List.of(shipment1, shipment2));
    }

    @Test
    void shouldThrowExceptionIfNoShipmentFoundWhenReturning() {
        when(hardwareShipmentRepository.findByHardwareMovement_Id(hardwareMovement.getId()))
                .thenReturn(Collections.emptyList());

        HardwareShipmentNotFoundException exception = assertThrows(
                HardwareShipmentNotFoundException.class,
                () -> hardwareShipmentService.markAsHardwareShipmentReturned(hardwareMovement.getId())
        );

        assertEquals("Hardware Shipment not found!", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionIfReturnDateBeforeReceivedDate() {
        shipment1.setHardwareEmployeeReceivedDate(LocalDate.now().plusDays(1)); // recebido no futuro

        when(hardwareShipmentRepository.findByHardwareMovement_Id(hardwareMovement.getId()))
                .thenReturn(List.of(shipment1));

        InvalidDateException exception = assertThrows(
                InvalidDateException.class,
                () -> hardwareShipmentService.markAsHardwareShipmentReturned(hardwareMovement.getId())
        );

        assertEquals("Return date cannot be before Employee Received date!", exception.getMessage());
    }

    @Test
    void shouldMarkAsInstitutionReceivedSuccessfully() {
        shipment1.setHardwareEmployeeReceivedDate(LocalDate.now().minusDays(5));
        shipment1.setHardwareReturnDate(LocalDate.now().minusDays(1));
        hardware1.setStatus(HardwareStatus.UNAVAILABLE);

        when(hardwareShipmentRepository.findByHardwareMovement_Id(hardwareMovement.getId()))
                .thenReturn(List.of(shipment1));

        hardwareShipmentService.markAsHardwareShipmentInstitutionReceived(hardwareMovement.getId());

        assertNotNull(shipment1.getHardwareInstitutionReceivedDate());
        assertEquals(HardwareStatus.AVAILABLE, shipment1.getHardware().getStatus());
        verify(hardwareShipmentRepository).saveAll(List.of(shipment1));
    }

    @Test
    void shouldThrowExceptionIfNoShipmentFoundWhenReceivingInInstitution() {
        when(hardwareShipmentRepository.findByHardwareMovement_Id(hardwareMovement.getId()))
                .thenReturn(Collections.emptyList());

        HardwareShipmentNotFoundException exception = assertThrows(
                HardwareShipmentNotFoundException.class,
                () -> hardwareShipmentService.markAsHardwareShipmentInstitutionReceived(hardwareMovement.getId())
        );

        assertEquals("Hardware Shipment not found!", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionIfInstitutionReceivedDateBeforeReturnDate() {
        shipment1.setHardwareReturnDate(LocalDate.now().plusDays(1)); // retorno no futuro

        when(hardwareShipmentRepository.findByHardwareMovement_Id(hardwareMovement.getId()))
                .thenReturn(List.of(shipment1));

        InvalidDateException exception = assertThrows(
                InvalidDateException.class,
                () -> hardwareShipmentService.markAsHardwareShipmentInstitutionReceived(hardwareMovement.getId())
        );

        assertEquals("Institution Received date cannot be before Return date!", exception.getMessage());
    }

    @Test
    void shouldReturnShipmentsByMovementId() {
        when(hardwareShipmentRepository.findByHardwareMovement_Id(hardwareMovement.getId()))
                .thenReturn(List.of(shipment1, shipment2));

        List<HardwareShipmentResponseDTO> result =
                hardwareShipmentService.getHardwareShipmentByHardwareMovementId(hardwareMovement.getId());

        assertEquals(2, result.size());
        assertEquals("1A000X", result.getFirst().hardwareSerialNumber());
    }

    @Test
    void shouldThrowExceptionIfNoShipmentFoundByMovementId() {
        when(hardwareShipmentRepository.findByHardwareMovement_Id(hardwareMovement.getId()))
                .thenReturn(Collections.emptyList());

        HardwareShipmentNotFoundException exception = assertThrows(
                HardwareShipmentNotFoundException.class,
                () -> hardwareShipmentService.getHardwareShipmentByHardwareMovementId(hardwareMovement.getId())
        );

        assertEquals("Hardware Shipment not found!", exception.getMessage());
    }

    @Test
    void shouldReturnAllShipments() {
        when(hardwareShipmentRepository.findAll()).thenReturn(List.of(shipment1, shipment2));

        List<HardwareShipmentResponseDTO> result = hardwareShipmentService.listAllShipment();

        assertNotNull(result);
        assertEquals(2, result.size());

        assertEquals(1L, result.get(0).id());
        assertEquals(7L, result.get(0).employeeId());
        assertEquals("1A000X", result.get(0).hardwareSerialNumber());
        assertEquals(74L, result.get(0).hardwareMovement());

        assertEquals(2L, result.get(1).id());
        assertEquals(7L, result.get(1).employeeId());
        assertEquals("7BWX8000Y", result.get(1).hardwareSerialNumber());
        assertEquals(74L, result.get(1).hardwareMovement());

        verify(hardwareShipmentRepository).findAll();
        verify(mapper, times(2)).toResponseDTO(any(HardwareShipment.class));
    }
}
