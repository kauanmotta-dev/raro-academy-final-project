package br.com.raroacademy.rarohardwares.hardware;

import br.com.raroacademy.rarohardwares.domain.employee.entity.Employee;
import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.Hardware;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaremovement.entity.HardwareMovement;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwareshipment.dto.HardwareShipmentRequestDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwareshipment.dto.HardwareShipmentResponseDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwareshipment.identity.HardwareShipment;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwareshipment.mapper.HardwareShipmentMapper;
import br.com.raroacademy.rarohardwares.exception.hardware.HardwareShipmentNotFoundException;
import br.com.raroacademy.rarohardwares.exception.hardware.InvalidDateException;
import br.com.raroacademy.rarohardwares.repository.employee.EmployeeRepository;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareMovementRepository;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareRepository;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareShipmentRepository;
import br.com.raroacademy.rarohardwares.service.hardware.HardwareShipmentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.lang.reflect.Method;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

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
        employee.setAtivo(true);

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
                    shipment.getHardwareShipping(),
                    shipment.getHardwareReceivedDate(),
                    shipment.getHardwareReturnDate(),
                    shipment.getObservation()
            );
        });
    }

    @Test
    void shouldRegisterHardwareMovement() throws Exception {

        List<Hardware> hardwares = List.of(hardware1, hardware2);

        HardwareShipmentRequestDTO requestDTO = new HardwareShipmentRequestDTO(
                List.of(hardware1.getSerialNumber(), hardware2.getSerialNumber()),
                employee.getCpf(),
                hardwareMovement.getId(),
                LocalDate.now(),
                null,
                null,
                hardwareMovement.getObservation()
        );

        when(employeeRepository.findByCPF(employee.getCpf())).thenReturn(Optional.of(employee));
        when(hardwareRepository.findBySerialNumber(requestDTO.hardwareSerialNumber())).thenReturn(hardwares);
        when(hardwareMovementRepository.findById(hardwareMovement.getId())).thenReturn(Optional.of(hardwareMovement));

        Method method = HardwareShipmentService.class.getDeclaredMethod("registerHardwareMovement", HardwareShipmentRequestDTO.class);
        method.setAccessible(true);
        List<HardwareShipmentResponseDTO> responseDTOList = (List<HardwareShipmentResponseDTO>) method.invoke(hardwareShipmentService, requestDTO);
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

        shipment1.setHardwareShipping(LocalDate.of(2025, 7, 10));

        shipment2.setHardwareShipping(LocalDate.of(2025, 7, 10));

        List<HardwareShipment> shipments = List.of(shipment1, shipment2);

        when(hardwareShipmentRepository.findByHardwareMovement_Id(hardwareMovement.getId())).thenReturn(shipments);

        hardwareShipmentService.markAsHardwareShipmentReceived(hardwareMovement.getId());

        assertEquals(LocalDate.now(), shipments.get(0).getHardwareReceivedDate());
        assertNotNull(shipments.get(0).getHardwareReceivedDate());
        assertEquals(LocalDate.now(), shipments.get(1).getHardwareReceivedDate());
        assertNotNull(shipments.get(1).getHardwareReceivedDate());
    }

    @Test
    void MarkAsHardwareShipmentReceivedShouldThrowHardwareMovementNotFoundException(){

        when(hardwareShipmentRepository.findByHardwareMovement_Id(hardwareMovement.getId()))
                .thenReturn(Collections.emptyList());

        // Verifica se a exceção esperada é lançada
        assertThrows(HardwareShipmentNotFoundException.class, () ->
            hardwareShipmentService.markAsHardwareShipmentReceived(hardwareMovement.getId()));
    }

    @Test
    void MarkAsHardwareShipmentReceivedShouldThrowInvalidDateException(){

        shipment1.setHardwareShipping(LocalDate.now().plusDays(1));

        shipment2.setHardwareShipping(LocalDate.now().plusDays(1));

        List<HardwareShipment> shipments = List.of(shipment1, shipment2);

        when(hardwareShipmentRepository.findByHardwareMovement_Id(hardwareMovement.getId())).thenReturn(shipments);

        assertThrows(InvalidDateException.class,
                () -> hardwareShipmentService.markAsHardwareShipmentReceived(hardwareMovement.getId()));
    }


    @Test
    void shouldMarkAsHardwareShipmentReturned(){

        shipment1.setHardwareShipping(LocalDate.of(2025, 7, 10));

        shipment2.setHardwareShipping(LocalDate.of(2025, 7, 10));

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

        shipment1.setHardwareShipping(LocalDate.now().plusDays(1));

        shipment2.setHardwareShipping(LocalDate.now().plusDays(1));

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
}
