package br.com.raroacademy.rarohardwares.employee;

import br.com.raroacademy.rarohardwares.domain.address.dto.AddressResponseDTO;
import br.com.raroacademy.rarohardwares.domain.address.entity.Address;
import br.com.raroacademy.rarohardwares.domain.address.mapper.AddressMapper;
import br.com.raroacademy.rarohardwares.domain.employee.dto.*;
import br.com.raroacademy.rarohardwares.domain.employee.entity.Employee;
import br.com.raroacademy.rarohardwares.domain.employee.mapper.EmployeeMapper;
import br.com.raroacademy.rarohardwares.exceptions.employee.EmployeeNotFoundException;
import br.com.raroacademy.rarohardwares.exceptions.employee.InvalidContractDateException;
import br.com.raroacademy.rarohardwares.repository.employee.EmployeeRepository;
import br.com.raroacademy.rarohardwares.service.address.AddressService;
import br.com.raroacademy.rarohardwares.service.employee.EmployeeService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @InjectMocks
    private EmployeeService employeeService;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private AddressService addressService;

    @Mock
    private EmployeeMapper employeeMapper;

    @Mock
    private AddressMapper addressMapper;

//    @Test
//    void shouldCreateEmployeeSuccessfully() {
//        // Arrange
//        EmployeeRequestDTO request = new EmployeeRequestDTO(
//                "89012345009", "Ana Beatriz da Cunha", LocalDate.of(2023, 3, 15),
//                "01311-300", "101", "Apto 8B", "(11) 97856-1234", "Notebook Dell Latitude, Monitor LG 24'', Headset Logitech"
//        );
//
//        AddressResponseDTO viaCep = new AddressResponseDTO(
//                "01311-300", "Avenida Paulista", "Apto 8B", "101", "Bela Vista", "São Paulo",
//                "SP", "São Paulo", "Sudeste"
//        );
//
//        Employee employee = new Employee();
//        employee.setCpf(request.cpf());
//        employee.setName(request.name());
//
//        when(employeeRepository.findByCpf(request.cpf())).thenReturn(Optional.empty());
//        when(addressService.findByCep(request.zipCode())).thenReturn(viaCep);
//        when(employeeRepository.save(any(Employee.class))).thenReturn(employee);
//        when(employeeMapper.toResponseDTO(any())).thenReturn(
//                new EmployeeResponseDTO(1L, "89012345009", "Ana Beatriz da Cunha", request.contractStart(), null, List.of(viaCep), request.requiredHardware())
//        );
//
//        // Act
//        EmployeeResponseDTO result = employeeService.createEmployee(request);
//
//        // Assert
//        assertEquals("Ana Beatriz da Cunha", result.name());
//        assertEquals("89012345009", result.cpf());
//        verify(employeeRepository).save(any(Employee.class));
//    }

//    @Test
//    void shouldUpdateEmployeeSuccessfully() {
//        // Arrange
//        Long employeeId = 2L;
//        Employee employee = new Employee();
//        employee.setId(employeeId);
//        employee.setAddresses(new ArrayList<>());
//
//        EmployeeUpdateRequestDTO updateDTO = new EmployeeUpdateRequestDTO(
//                "Rafael Oliveira Mendes", "(21) 92345-6789", "22290-240", "Cobertura 2", "MacBook Pro, Dock Station", "302"
//        );
//
//        AddressResponseDTO viaCep = new AddressResponseDTO(
//                "22290-240", "Rua Prudente de Morais", "Cobertura 2", "302", "Ipanema", "Rio de Janeiro",
//                "RJ", "Rio de Janeiro", "Sudeste"
//        );
//
//        Address updatedAddress = new Address();
//
//        when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(employee));
//        when(addressService.findByCep(updateDTO.zipCode())).thenReturn(viaCep);
//        when(addressMapper.toEntity(any(), any())).thenReturn(updatedAddress);
//        when(employeeRepository.save(any(Employee.class))).thenReturn(employee);
//        when(employeeMapper.toResponseDTO(any())).thenReturn(
//                new EmployeeResponseDTO(2L, "56473829100", "Rafael Oliveira Mendes", LocalDate.of(2022, 5, 10), null, List.of(viaCep), "MacBook Pro, Dock Station")
//        );
//
//        // Act
//        EmployeeResponseDTO result = employeeService.updateEmployeeById(employeeId, updateDTO);
//
//        // Assert
//        assertEquals("Rafael Oliveira Mendes", result.name());
//        verify(employeeRepository).save(employee);
//    }
//
//    @Test
//    void shouldThrowWhenTerminationBeforeStart() {
//        // Arrange
//        Long employeeId = 1L;
//        Employee employee = new Employee();
//        employee.setId(employeeId);
//        employee.setContractStart(LocalDate.of(2024, 7, 1));
//        EmployeInactivateDTO dto = new EmployeInactivateDTO(LocalDate.of(2024, 6, 30));
//        when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(employee));
//
//        // Act & Assert
//        assertThrows(InvalidContractDateException.class,
//                () -> employeeService.inactiveEmployeeId(employeeId, dto));
//    }
//
//    @Test
//    void shouldInactivateEmployeeSuccessfully() {
//        // Arrange
//        Long employeeId = 3L;
//        LocalDate start = LocalDate.of(2022, 4, 5);
//        LocalDate end = LocalDate.of(2024, 6, 20);
//        Employee employee = new Employee();
//        employee.setId(employeeId);
//        employee.setContractStart(start);
//        EmployeInactivateDTO dto = new EmployeInactivateDTO(end);
//
//        when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(employee));
//        when(employeeRepository.save(employee)).thenReturn(employee);
//        when(employeeMapper.toResponseDTO(employee)).thenReturn(
//                new EmployeeResponseDTO(3L, "32165498700", "Camila dos Santos", start, end, null, "Desktop Lenovo")
//        );
//
//        // Act
//        EmployeeResponseDTO result = employeeService.inactiveEmployeeId(employeeId, dto);
//
//        // Assert
//        assertEquals(end, result.contractTermination());
//    }
//
//    @Test
//    void shouldReturnListOfEmployeesByNameSuccessfully() {
//        // Arrange
//        String name = "João";
//        Employee emp1 = new Employee();
//        emp1.setId(1L);
//        emp1.setName("João da Silva");
//
//        Employee emp2 = new Employee();
//        emp2.setId(2L);
//        emp2.setName("João Pereira");
//
//        List<Employee> employees = List.of(emp1, emp2);
//
//        when(employeeRepository.findByNameContaining(name)).thenReturn(employees);
//        when(employeeMapper.toResponseDTO(emp1)).thenReturn(
//                new EmployeeResponseDTO(1L, "12345678910", "João da Silva", LocalDate.now(), null, null, "Notebook"));
//        when(employeeMapper.toResponseDTO(emp2)).thenReturn(
//                new EmployeeResponseDTO(2L, "09876543210", "João Pereira", LocalDate.now(), null, null, "Monitor"));
//
//        // Act
//        List<EmployeeResponseDTO> result = employeeService.getEmployeeByName(name);
//
//        // Assert
//        assertEquals(2, result.size());
//        assertEquals("João da Silva", result.get(0).name());
//        assertEquals("João Pereira", result.get(1).name());
//    }
//
//    @Test
//    void shouldThrowWhenNoEmployeeFoundByName() {
//        // Arrange
//        String name = "Wagner";
//        when(employeeRepository.findByNameContaining(name)).thenReturn(Collections.emptyList());
//
//        // Act & Assert
//        assertThrows(EmployeeNotFoundException.class, () -> employeeService.getEmployeeByName(name));
//    }

//    @Test
//    void shouldDeleteInactiveEmployeesOlderThanTwoYears() {
//        // Arrange
//        LocalDate now = LocalDate.now();
//        LocalDate expectedDate = now.minusYears(2);
//
//        // Act
//        employeeService.deleteInactiveEmployeesOlderThanTwoYears();
//
//        // Assert
//        verify(employeeRepository, times(1)).deleteAllInactiveBefore(expectedDate);
//    }

//    @Test
//    void shouldThrowWhenUpdatingNonExistentEmployee() {
//        // Arrange
//        Long employeeId = 99L;
//        EmployeeUpdateRequestDTO updateDTO = new EmployeeUpdateRequestDTO(
//                "Carlos Silva", "(11) 99999-1234", "01001-000", "Apto 12", "Notebook", "101"
//        );
//        when(employeeRepository.findById(employeeId)).thenReturn(Optional.empty());
//
//        // Act & Assert
//        assertThrows(EmployeeNotFoundException.class, () -> employeeService.updateEmployeeById(employeeId, updateDTO));
//    }
//
//    @Test
//    void shouldThrowWhenInactivatingNonExistentEmployee() {
//        // Arrange
//        Long id = 123L;
//        EmployeInactivateDTO dto = new EmployeInactivateDTO(LocalDate.now());
//        when(employeeRepository.findById(id)).thenReturn(Optional.empty());
//
//        // Act & Assert
//        assertThrows(EmployeeNotFoundException.class, () -> employeeService.inactiveEmployeeId(id, dto));
//    }
//
//    @Test
//    void shouldThrowWhenContractTerminationDateIsNull() {
//        // Arrange
//        Long id = 1L;
//        Employee employee = new Employee();
//        employee.setId(id);
//        employee.setContractStart(LocalDate.of(2024, 1, 1));
//        EmployeInactivateDTO dto = new EmployeInactivateDTO(null);
//        when(employeeRepository.findById(id)).thenReturn(Optional.of(employee));
//
//        // Act & Assert
//        assertThrows(InvalidContractDateException.class, () -> employeeService.inactiveEmployeeId(id, dto));
//    }
//
//    @Test
//    void shouldThrowWhenDeletingNonExistentEmployeeById() {
//        // Arrange
//        Long id = 555L;
//        when(employeeRepository.findById(id)).thenReturn(Optional.empty());
//
//        // Act & Assert
//        assertThrows(EmployeeNotFoundException.class, () -> employeeService.deleteEmployeeId(id));
//    }

}
