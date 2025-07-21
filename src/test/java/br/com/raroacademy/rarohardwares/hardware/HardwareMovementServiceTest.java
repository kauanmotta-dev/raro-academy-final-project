package br.com.raroacademy.rarohardwares.hardware;

import br.com.raroacademy.rarohardwares.domain.employee.entity.Employee;
import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.Hardware;
import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.HardwareStatus;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaremovement.dto.HardwareMovementRequestDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaremovement.dto.HardwareMovementResponseDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaremovement.entity.HardwareMovement;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaremovement.entity.TypeMovement;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.entity.HardwareTypes;
import br.com.raroacademy.rarohardwares.domain.hardware.requiredhardware.entity.RequiredHardware;
import br.com.raroacademy.rarohardwares.exception.employee.EmployeeNotFoundException;
import br.com.raroacademy.rarohardwares.exception.hardware.HardwareMovementNotFoundException;
import br.com.raroacademy.rarohardwares.exception.hardware.HardwareNotFoundException;
import br.com.raroacademy.rarohardwares.exception.hardware.HardwareValidationException;
import br.com.raroacademy.rarohardwares.repository.employee.EmployeeRepository;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareMovementRepository;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareRepository;
import br.com.raroacademy.rarohardwares.service.hardware.HardwareMovementService;
import br.com.raroacademy.rarohardwares.service.hardware.HardwareShipmentService;
import br.com.raroacademy.rarohardwares.service.hardware.HardwareTypesService;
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
public class HardwareMovementServiceTest {

    @InjectMocks
    private HardwareMovementService hardwareMovementService;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private HardwareRepository hardwareRepository;

    @Mock
    private HardwareMovementRepository hardwareMovementRepository;

    @Mock
    private HardwareShipmentService hardwareShipmentService;

    @Mock
    private HardwareTypesService hardwareTypesService;

    @Mock
    private InventoryManagerService inventoryManagerService;

    private HardwareMovementRequestDTO baseRequest;
    private Hardware hardware1, hardware2;
    private Employee employee;
    private HardwareMovement hardwareMovement;

    @BeforeEach
    void setup() {

        employee = new Employee();
        employee.setId(7L);
        employee.setCpf("999.999.999-99");
        employee.setName("Employee");
        employee.setContractTermination(null);
        employeeRepository.save(employee);

        hardware1 = new Hardware();
        hardware1.setSerialNumber("1A000X");

        hardware2 = new Hardware();
        hardware2.setSerialNumber("7BWX8000Y");

        hardwareMovement = new HardwareMovement();
        hardwareMovement.setId(1L);
        hardwareMovement.setEmployee(employee);
        hardwareMovement.setHardware(List.of(hardware1, hardware2));


        baseRequest = new HardwareMovementRequestDTO(
                "999.999.999-99",
                List.of("1A000X", "7BWX8000Y"),
                TypeMovement.ENTREGA,
                "Para home office"
        );
    }

    @Test
    void shouldMakeHardwareMovementSuccessfully() throws Exception {

        InventoryManagerService inventoryManagerService = mock(InventoryManagerService.class);


        hardware1.setStatus(HardwareStatus.AVAILABLE);
        hardware2.setStatus(HardwareStatus.AVAILABLE);

        when(employeeRepository.findByCpf("999.999.999-99")).thenReturn(Optional.of(employee));
        when(hardwareRepository.findBySerialNumberIn(List.of("1A000X", "7BWX8000Y"))).thenReturn(List.of(hardware1, hardware2));
        when(hardwareMovementRepository.save(any())).thenAnswer(i -> i.getArgument(0));


        Method metodoProtected = HardwareMovementService.class.getDeclaredMethod("makeHardwareMovement", HardwareMovementRequestDTO.class);
        metodoProtected.setAccessible(true);

        HardwareMovementResponseDTO response = (HardwareMovementResponseDTO) metodoProtected.invoke(hardwareMovementService, baseRequest);

        assertEquals("Employee", response.employeeName());
        assertEquals(2 ,response.hardwareSerialNumber().size());
        assertEquals(TypeMovement.ENTREGA, response.type());
    }

    @Test
    void shouldThrowEmployeeNotFoundExceptionWhenCPFNotFound() {

        when(employeeRepository.findByCpf("999.999.999-99")).thenReturn(Optional.empty());

        assertThrows(br.com.raroacademy.rarohardwares.exception.employee.EmployeeNotFoundException.class, () -> hardwareMovementService.makeHardwareMovement(baseRequest));
    }

    @Test
    void shouldThrowHardwareValidationExceptionWhenHardwareNotFound() {

        when(employeeRepository.findByCpf("999.999.999-99")).thenReturn(Optional.of(employee));
        when(hardwareRepository.findBySerialNumberIn(List.of("1A000X", "7BWX8000Y"))).thenReturn(List.of());

        assertThrows(HardwareValidationException.class, () -> hardwareMovementService.makeHardwareMovement(baseRequest));
    }

    @Test
    void shouldThrowHardwareValidationExceptionWhenHardwareUnavailable() {

        hardware1.setStatus(HardwareStatus.DAMAGED);

        when(employeeRepository.findByCpf("999.999.999-99")).thenReturn(Optional.of(employee));
        when(hardwareRepository.findBySerialNumberIn(List.of("1A000X", "7BWX8000Y"))).thenReturn(List.of(hardware1));

        assertThrows(HardwareValidationException.class, () -> hardwareMovementService.makeHardwareMovement(baseRequest));
    }

    @Test
    void shouldFindByHardwareMovementIdSuccessfully() {

        when(hardwareMovementRepository.findById(1L)).thenReturn(Optional.of(hardwareMovement));

        HardwareMovementResponseDTO found = hardwareMovementService.findByHardwareMovementId(1L);

        assertNotNull(found);
        assertEquals(1L, found.id());
    }

    @Test
    void shouldThrowExceptionWhenHardwareMovementIdNotFound() {
        when(hardwareMovementRepository.findById(749L)).thenReturn(Optional.empty());

        assertThrows(HardwareMovementNotFoundException.class, () -> {
            hardwareMovementService.findByHardwareMovementId(749L);
        });
    }

    @Test
    void shouldFindHardwareMovementsByEmployeeCPF() {

        Hardware hardware3 = new Hardware();
        Employee employee2 = new Employee();
        HardwareMovement hardwareMovement2 = new HardwareMovement();
        hardwareMovement2.setHardware(List.of(hardware3));
        hardwareMovement2.setEmployee(employee2);

        List<HardwareMovement> hardawreMovements = List.of(hardwareMovement,hardwareMovement2);
        when(hardwareMovementRepository.findByEmployeeCpf(employee.getCpf())).thenReturn(hardawreMovements);

        List<HardwareMovementResponseDTO> result = hardwareMovementService.findHardwareMovementByEmployeeCPF(employee.getCpf());

        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertEquals(2, result.size());
    }

    @Test
    void shouldThrowEmployeeNotFoundExceptionWhenFindHardwareMovementByEmployeeCPF() {

        when(hardwareMovementRepository.findByEmployeeCpf(employee.getCpf()))
                .thenReturn(Collections.emptyList());

        br.com.raroacademy.rarohardwares.exception.employee.EmployeeNotFoundException exception = assertThrows(
                br.com.raroacademy.rarohardwares.exception.employee.EmployeeNotFoundException.class,
                () -> hardwareMovementService.findHardwareMovementByEmployeeCPF(employee.getCpf())
        );

        assertThrows(br.com.raroacademy.rarohardwares.exception.employee.EmployeeNotFoundException.class, () -> hardwareMovementService.findHardwareMovementByEmployeeCPF(employee.getCpf()));
    }

    @Test
    void shouldReturnAllHardwareMovements() {
        Hardware hardware3 = new Hardware();
        Employee employee2 = new Employee();
        HardwareMovement hardwareMovement2 = new HardwareMovement();
        hardwareMovement2.setHardware(List.of(hardware3));
        hardwareMovement2.setEmployee(employee2);

        when(hardwareMovementRepository.findAll()).thenReturn(List.of(hardwareMovement, hardwareMovement2));

        List<HardwareMovementResponseDTO> result = hardwareMovementService.findAllHardwareMovement();

        assertEquals(2, result.size());
    }

    @Test
    void shouldReturnEmptyListWhenNoMovementsExist() {
        when(hardwareMovementRepository.findAll()).thenReturn(Collections.emptyList());

        assertThrows(HardwareMovementNotFoundException.class,
                () -> hardwareMovementService.findAllHardwareMovement());
    }

    @Test
    void shouldUpdateHardwareMovementSuccessfully() {
        Long id = 1L;
        HardwareMovement existingMovement = new HardwareMovement();
        existingMovement.setId(id);
        existingMovement.setEmployee(employee);
        existingMovement.setHardware(List.of(hardware1));
        existingMovement.setType(TypeMovement.ENTREGA);
        existingMovement.setObservation("Old observation");

        HardwareMovementRequestDTO updateRequest = new HardwareMovementRequestDTO(
                employee.getCpf(),
                List.of(hardware1.getSerialNumber()),
                TypeMovement.MAINTENANCE,
                "Updated observation"
        );

        when(hardwareMovementRepository.findById(id)).thenReturn(Optional.of(existingMovement));
        when(employeeRepository.findByCpf(employee.getCpf())).thenReturn(Optional.of(employee));
        when(hardwareRepository.findBySerialNumberIn(updateRequest.hardwareSerialNumber())).thenReturn(List.of(hardware1));
        when(hardwareMovementRepository.save(any(HardwareMovement.class))).thenAnswer(i -> i.getArgument(0));

        HardwareMovementResponseDTO response = hardwareMovementService.updateHardwareMovement(id, updateRequest);

        assertEquals(id, response.id());
        assertEquals(employee.getName(), response.employeeName());
        assertEquals(updateRequest.type(), response.type());
        assertEquals(updateRequest.observation(), response.observation());
        assertTrue(response.hardwareSerialNumber().contains(hardware1.getSerialNumber()));

        verify(hardwareMovementRepository).save(existingMovement);
    }

    @Test
    void shouldThrowHardwareMovementNotFoundExceptionWhenIdDoesNotExist() {
        Long id = 999L;
        HardwareMovementRequestDTO updateRequest = new HardwareMovementRequestDTO(
                employee.getCpf(),
                List.of(hardware1.getSerialNumber()),
                TypeMovement.ENTREGA,
                "Obs"
        );

        when(hardwareMovementRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(HardwareMovementNotFoundException.class,
                () -> hardwareMovementService.updateHardwareMovement(id, updateRequest)
        );
    }

    @Test
    void shouldThrowEmployeeNotFoundExceptionWhenEmployeeCpfNotFound() {

        HardwareMovementRequestDTO updateRequest = new HardwareMovementRequestDTO(
                "000.000.000-00",
                List.of(hardware1.getSerialNumber()),
                TypeMovement.MAINTENANCE,
                "Obs"
        );

        when(hardwareMovementRepository.findById(hardwareMovement.getId())).thenReturn(Optional.of(hardwareMovement));
        when(employeeRepository.findByCpf(updateRequest.employeeCPF())).thenReturn(Optional.empty());

        assertThrows(EmployeeNotFoundException.class,
                () -> hardwareMovementService.updateHardwareMovement(hardwareMovement.getId(), updateRequest)
        );
    }

    @Test
    void shouldThrowHardwareNotFoundExceptionWhenHardwareSerialsNotFound() {

        List<String> requestedSerials = List.of("1A000X", "7BWX8000Y");
        HardwareMovementRequestDTO updateRequest = new HardwareMovementRequestDTO(
                employee.getCpf(),
                requestedSerials,
                TypeMovement.MAINTENANCE,
                "Obs"
        );

        when(hardwareMovementRepository.findById(hardwareMovement.getId())).thenReturn(Optional.of(hardwareMovement));
        when(employeeRepository.findByCpf(employee.getCpf())).thenReturn(Optional.of(employee));
        when(hardwareRepository.findBySerialNumberIn(requestedSerials)).thenReturn(List.of(hardware1));

        assertThrows(HardwareNotFoundException.class,
                () -> hardwareMovementService.updateHardwareMovement(hardwareMovement.getId(), updateRequest)
        );
    }

    @Test
    void shouldThrowExceptionWhenEmployeeIsInactiveInMakeHardwareMovement() {
        employee.setContractTermination(LocalDate.now().minusDays(1));
        when(employeeRepository.findByCpf(baseRequest.employeeCPF())).thenReturn(Optional.of(employee));

        assertThrows(EmployeeNotFoundException.class,
                () -> hardwareMovementService.makeHardwareMovement(baseRequest)
        );
    }

    @Test
    void shouldThrowExceptionWhenEmployeeIsInactiveInUpdateHardwareMovement() {
        employee.setContractTermination(LocalDate.now().minusDays(1));

        when(employeeRepository.findByCpf(baseRequest.employeeCPF())).thenReturn(Optional.of(employee));
        when(hardwareMovementRepository.findById(hardwareMovement.getId())).thenReturn(Optional.of(hardwareMovement));

        assertThrows(EmployeeNotFoundException.class,
                () -> hardwareMovementService.updateHardwareMovement(hardwareMovement.getId(), baseRequest)
        );
    }


}