package br.com.raroacademy.rarohardwares.employee;

import br.com.raroacademy.rarohardwares.domain.address.dto.AddressRequestDTO;
import br.com.raroacademy.rarohardwares.domain.address.dto.AddressResponseDTO;
import br.com.raroacademy.rarohardwares.domain.address.dto.ViaCepResponseDTO;
import br.com.raroacademy.rarohardwares.domain.address.entity.Address;
import br.com.raroacademy.rarohardwares.domain.address.mapper.AddressMapper;
import br.com.raroacademy.rarohardwares.domain.employee.dto.*;
import br.com.raroacademy.rarohardwares.domain.employee.entity.Employee;
import br.com.raroacademy.rarohardwares.domain.employee.mapper.EmployeeMapper;
import br.com.raroacademy.rarohardwares.exception.employee.*;
import br.com.raroacademy.rarohardwares.repository.employee.EmployeeRepository;
import br.com.raroacademy.rarohardwares.service.address.AddressService;
import br.com.raroacademy.rarohardwares.service.employee.EmployeeService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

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

    @Test
    void shouldCreateEmployeeSuccessfully() {
        // Arrange
        EmployeeRequestDTO request = new EmployeeRequestDTO(
                "89012345009", "Ana Beatriz da Cunha", LocalDate.of(2023, 3, 15),
                "01311-300", "101", "Apto 8B", "(11) 97856-1234"
        );

        ViaCepResponseDTO viaCep = new ViaCepResponseDTO(
                "01311-300", "Avenida Paulista", "Apto 8B", "101", "Bela Vista", "São Paulo",
                "SP", "São Paulo", "Sudeste"
        );

        AddressResponseDTO addressResponse = new AddressResponseDTO(
                "01311-300", "Avenida Paulista", "Apto 8B", "101", "Bela Vista", "São Paulo",
                "SP", "São Paulo", "Sudeste"
        );

        Employee employee = new Employee();
        employee.setCpf(request.cpf());
        employee.setName(request.name());

        when(employeeRepository.findByCpf(request.cpf())).thenReturn(Optional.empty());
        when(addressService.findByCep(request.zipCode())).thenReturn(viaCep);
        when(addressMapper.toAddressResponseDTO(viaCep)).thenReturn(addressResponse);
        when(employeeRepository.save(any(Employee.class))).thenReturn(employee);
        when(employeeMapper.toResponseDTO(any())).thenReturn(
                new EmployeeResponseDTO(1L, "89012345009", "Ana Beatriz da Cunha", "999999999", request.contractStart(), null, List.of(addressResponse))
        );

        // Act
        EmployeeResponseDTO result = employeeService.createEmployee(request);

        // Assert
        assertEquals("Ana Beatriz da Cunha", result.name());
        assertEquals("89012345009", result.cpf());
        verify(employeeRepository).save(any(Employee.class));
    }

    @Test
    void shouldReturnAllEmployeesSuccessfully() {
        Employee emp1 = new Employee();
        emp1.setId(1L);
        emp1.setName("Wagner Moura");

        Employee emp2 = new Employee();
        emp2.setId(2L);
        emp2.setName("Fernanda Lima");

        when(employeeRepository.findAll()).thenReturn(List.of(emp1, emp2));
        when(employeeMapper.toResponseDTO(emp1)).thenReturn(new EmployeeResponseDTO(1L, "11111111111", "Lucas Costa", "999999999", LocalDate.now(), null, null));
        when(employeeMapper.toResponseDTO(emp2)).thenReturn(new EmployeeResponseDTO(2L, "22222222222", "Fernanda Lima", "999999999", LocalDate.now(), null, null));

        List<EmployeeResponseDTO> result = employeeService.getEmployees();

        assertEquals(2, result.size());
    }

    @Test
    void shouldUpdateEmployeeSuccessfully() {
        // Arrange
        Long employeeId = 2L;
        Employee employee = new Employee();
        employee.setId(employeeId);
        employee.setCpf("56473829100");
        employee.setContractStart(LocalDate.of(2022, 5, 10));
        employee.setAddresses(new ArrayList<>());

        EmployeeUpdateRequestDTO updateDTO = new EmployeeUpdateRequestDTO(
                "Rafael Oliveira Mendes", "(21) 92345-6789", "22290-240", "Cobertura 2", "302"
        );

        ViaCepResponseDTO viaCep = new ViaCepResponseDTO(
                "22290-240", "Rua Prudente de Morais", "Cobertura 2", "302", "Ipanema", "Rio de Janeiro",
                "RJ", "Rio de Janeiro", "Sudeste"
        );

        AddressResponseDTO addressResponse = new AddressResponseDTO(
                "22290-240", "Rua Prudente de Morais", "Cobertura 2", "302", "Ipanema", "Rio de Janeiro",
                "RJ", "Rio de Janeiro", "Sudeste"
        );

        AddressRequestDTO addressRequest = new AddressRequestDTO(
                updateDTO.zipCode(), updateDTO.unit(), updateDTO.complement()
        );

        Address updatedAddress = new Address();
        updatedAddress.setZipCode("22290-240");
        updatedAddress.setStreet("Rua Prudente de Morais");
        updatedAddress.setComplement("Cobertura 2");
        updatedAddress.setUnit("302");
        updatedAddress.setDistrict("Ipanema");
        updatedAddress.setCity("Rio de Janeiro");
        updatedAddress.setUf("RJ");
        updatedAddress.setState("Rio de Janeiro");
        updatedAddress.setRegion("Sudeste");

        when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(employee));
        when(addressService.findByCep(updateDTO.zipCode())).thenReturn(viaCep);
        when(addressMapper.toAddressResponseDTO(viaCep)).thenReturn(addressResponse);
        when(addressMapper.toEntity(addressResponse, addressRequest)).thenReturn(updatedAddress);
        when(employeeRepository.save(any(Employee.class))).thenReturn(employee);
        when(employeeMapper.toResponseDTO(any())).thenReturn(
                new EmployeeResponseDTO(
                        employeeId,
                        "56473829100",
                        "Rafael Oliveira Mendes",
                        "999999999",
                        employee.getContractStart(),
                        null,
                        List.of(addressResponse)
                )
        );

        // Act
        EmployeeResponseDTO result = employeeService.updateEmployeeById(employeeId, updateDTO);

        // Assert
        assertEquals("Rafael Oliveira Mendes", result.name());
        assertEquals("56473829100", result.cpf());
        verify(employeeRepository).save(employee);
        verify(addressMapper).toEntity(addressResponse, addressRequest);
    }

    @Test
    void shouldThrowWhenCreatingEmployeeWithExistingCpf() {
        String cpf = "12345678900";
        EmployeeRequestDTO dto = new EmployeeRequestDTO(
                cpf, "Naruto da Silva", LocalDate.now(),
                "01000-000", "101", "Apto", "(11) 91234-5678"
        );

        when(employeeRepository.findByCpf(cpf)).thenReturn(Optional.of(new Employee()));

        assertThrows(EmployeeAlreadyExistsException.class, () -> employeeService.createEmployee(dto));
    }

    @Test
    void shouldThrowWhenTerminationBeforeStart() {
        // Arrange
        Long employeeId = 1L;
        Employee employee = new Employee();
        employee.setId(employeeId);
        employee.setContractStart(LocalDate.of(2024, 7, 1));
        EmployeInactivateDTO dto = new EmployeInactivateDTO(LocalDate.of(2024, 6, 30));
        when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(employee));

        // Act & Assert
        assertThrows(InvalidContractDateException.class,
                () -> employeeService.inactiveEmployeeId(employeeId, dto));
    }

    @Test
    void shouldInactivateEmployeeSuccessfully() {
        // Arrange
        Long employeeId = 3L;
        LocalDate start = LocalDate.of(2022, 4, 5);
        LocalDate end = LocalDate.of(2024, 6, 20);
        Employee employee = new Employee();
        employee.setId(employeeId);
        employee.setContractStart(start);
        EmployeInactivateDTO dto = new EmployeInactivateDTO(end);

        when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(employee));
        when(employeeRepository.save(employee)).thenReturn(employee);
        when(employeeMapper.toResponseDTO(employee)).thenReturn(
                new EmployeeResponseDTO(3L, "32165498700", "Camila dos Santos", "999999999", start, end, null)
        );

        // Act
        EmployeeResponseDTO result = employeeService.inactiveEmployeeId(employeeId, dto);

        // Assert
        assertEquals(end, result.contractTermination());
    }

    @Test
    void shouldReturnEmployeeByIdSuccessfully() {
        // Arrange
        Long id = 1L;
        Employee employee = new Employee();
        employee.setId(1L);
        employee.setName("Winglerson Douglas");

        when(employeeRepository.findById(id)).thenReturn(Optional.of(employee));
        when(employeeMapper.toResponseDTO(employee)).thenReturn(
                new EmployeeResponseDTO(1L, "12345678910", "Winglerson Douglas", "999999999", LocalDate.now(), null, null));

        EmployeeResponseDTO result = employeeService.getEmployeeById(id);

        // Assert
        assertEquals("Winglerson Douglas", result.name());
    }

    @Test
    void shouldReturnListOfEmployeesByNameSuccessfully() {
        // Arrange
        String name = "João";
        Employee emp1 = new Employee();
        emp1.setId(1L);
        emp1.setName("João da Silva");

        Employee emp2 = new Employee();
        emp2.setId(2L);
        emp2.setName("João Pereira");

        List<Employee> employees = List.of(emp1, emp2);

        when(employeeRepository.findByNameContaining(name)).thenReturn(employees);
        when(employeeMapper.toResponseDTO(emp1)).thenReturn(
                new EmployeeResponseDTO(1L, "12345678910", "João da Silva", "999999999", LocalDate.now(), null, null));
        when(employeeMapper.toResponseDTO(emp2)).thenReturn(
                new EmployeeResponseDTO(2L, "09876543210", "João Pereira", "999999999", LocalDate.now(), null, null));

        // Act
        List<EmployeeResponseDTO> result = employeeService.getEmployeeByName(name);

        // Assert
        assertEquals(2, result.size());
        assertEquals("João da Silva", result.get(0).name());
        assertEquals("João Pereira", result.get(1).name());
    }

    @Test
    void shouldThrowWhenNoEmployeeFoundById() {
        // Arrange
        Long id = 33L;
        when(employeeRepository.findById(id)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(EmployeeNotFoundException.class, () -> employeeService.getEmployeeById(id));
    }

    @Test
    void shouldThrowWhenNoEmployeeFoundByName() {
        // Arrange
        String name = "Wagner";
        when(employeeRepository.findByNameContaining(name)).thenReturn(Collections.emptyList());

        // Act & Assert
        assertThrows(EmployeeNotFoundException.class, () -> employeeService.getEmployeeByName(name));
    }

    @Test
    void shouldThrowWhenUpdatingNonExistentEmployee() {
        // Arrange
        Long employeeId = 99L;
        EmployeeUpdateRequestDTO updateDTO = new EmployeeUpdateRequestDTO(
                "Carlos Silva", "(11) 99999-1234", "01001-000", "Apto 12", "101"
        );
        when(employeeRepository.findById(employeeId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(EmployeeNotFoundException.class, () -> employeeService.updateEmployeeById(employeeId, updateDTO));
    }

    @Test
    void shouldThrowWhenInactivatingNonExistentEmployee() {
        // Arrange
        Long id = 123L;
        EmployeInactivateDTO dto = new EmployeInactivateDTO(LocalDate.now());
        when(employeeRepository.findById(id)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(EmployeeNotFoundException.class, () -> employeeService.inactiveEmployeeId(id, dto));
    }

    @Test
    void shouldDeleteSuccessfullyEmployee() {
        Long id = 1L;
        Employee employee = new Employee();
        employee.setId(id);

        when(employeeRepository.findById(id)).thenReturn(Optional.of(employee));
        doNothing().when(employeeRepository).delete(employee);

        String result = employeeService.deleteEmployeeId(id);

        assertEquals("Employee has been deleted", result);
        verify(employeeRepository, times(1)).delete(employee);
    }

    @Test
    void shouldThrowWhenDeletingNonExistentEmployeeById() {
        // Arrange
        Long id = 555L;
        when(employeeRepository.findById(id)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(EmployeeNotFoundException.class, () -> employeeService.deleteEmployeeId(id));
    }

    @Test
    void shouldThrowDeletionExceptionWhenDataIntegrityViolation() {
        Long id = 66L;
        Employee employee = new Employee();
        employee.setId(id);

        when(employeeRepository.findById(id)).thenReturn(Optional.of(employee));
        doThrow(DataIntegrityViolationException.class).when(employeeRepository).delete(employee);

        EmployeeDeletionException thrown = assertThrows(EmployeeDeletionException.class,
                () -> employeeService.deleteEmployeeId(id));

        assertEquals("Cannot delete employee with ID 66 because there are related records.", thrown.getMessage());
        verify(employeeRepository, times(1)).delete(employee);
    }

    @Test
    void shouldThrowWhenContractTerminationDateIsNull() {
        // Arrange
        Long id = 1L;
        Employee employee = new Employee();
        employee.setId(id);
        employee.setContractStart(LocalDate.of(2024, 1, 1));
        EmployeInactivateDTO dto = new EmployeInactivateDTO(null);
        when(employeeRepository.findById(id)).thenReturn(Optional.of(employee));

        // Act & Assert
        assertThrows(InvalidContractDateException.class, () -> employeeService.inactiveEmployeeId(id, dto));
    }



    @Test
    void shouldThrowWhenReactivationDateIsNull() {
        Long id = 1L;
        Employee employee = new Employee();
        employee.setContractStart(LocalDate.of(2024, 1, 1));
        employee.setContractTermination(LocalDate.of(2024, 6, 1)); // inativo

        when(employeeRepository.findById(id)).thenReturn(Optional.of(employee));

        EmployeReactivateDTO dto = new EmployeReactivateDTO(null);

        assertThrows(InvalidContractDateException.class, () -> employeeService.reactivateEmployeeId(id, dto));
    }

    @Test
    void shouldReactiveSuccessfullyEmployee() {
        Long id = 43L;
        Employee employee = new Employee();
        employee.setContractStart(LocalDate.of(2024,8,19));
        employee.setContractTermination(LocalDate.of(2025,4,13));

        EmployeReactivateDTO employeReactivateDTO = new EmployeReactivateDTO(LocalDate.now().plusDays(1));

        when(employeeRepository.findById(id)).thenReturn(Optional.of(employee));
        employeeService.reactivateEmployeeId(id,employeReactivateDTO);

        assertEquals(employee.getContractStart(),employeReactivateDTO.contractStart());

    }

    @Test
    void shouldThrowWhenEmployeeIsAlreadyActive() {
        Long id = 2L;
        Employee employee = new Employee();
        employee.setContractStart(LocalDate.now());
        employee.setContractTermination(null);

        when(employeeRepository.findById(id)).thenReturn(Optional.of(employee));

        EmployeReactivateDTO dto = new EmployeReactivateDTO(LocalDate.now().plusDays(1));

        assertThrows(EmployeeReactivationException.class, () -> employeeService.reactivateEmployeeId(id, dto));
    }

    @Test
    void shouldThrowWhenReactivationDateIsBeforeStart() {
        Long id = 3L;
        Employee employee = new Employee();
        employee.setContractStart(LocalDate.of(2024, 1, 1));
        employee.setContractTermination(LocalDate.of(2024, 6, 1));

        when(employeeRepository.findById(id)).thenReturn(Optional.of(employee));

        EmployeReactivateDTO dto = new EmployeReactivateDTO(LocalDate.of(2023, 12, 31));

        assertThrows(InvalidContractDateException.class, () -> employeeService.reactivateEmployeeId(id, dto));
    }

    @Test
    void shouldThrowWhenReactivationDateIsBeforeToday() {
        Long id = 4L;
        Employee employee = new Employee();
        employee.setContractStart(LocalDate.of(2024, 1, 1));
        employee.setContractTermination(LocalDate.of(2024, 6, 1));

        when(employeeRepository.findById(id)).thenReturn(Optional.of(employee));

        EmployeReactivateDTO dto = new EmployeReactivateDTO(LocalDate.now().minusDays(1));

        assertThrows(InvalidContractDateException.class, () -> employeeService.reactivateEmployeeId(id, dto));
    }

    @Test
    void shouldThrowEmployeeNotFoundExceptionInReactiveEmployee(){

        Long id = 1L;
        EmployeReactivateDTO dto = new EmployeReactivateDTO(LocalDate.now());

        when(employeeRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(EmployeeNotFoundException.class,
                () -> employeeService.reactivateEmployeeId(id, dto));
    }
}
