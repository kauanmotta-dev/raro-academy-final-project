package br.com.raroacademy.rarohardwares.employee;

import br.com.raroacademy.rarohardwares.repository.employee.EmployeeRepository;
import br.com.raroacademy.rarohardwares.scheduler.employee.EmployeeScheduler;
import br.com.raroacademy.rarohardwares.service.employee.EmployeeService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EmployeeSchedulerTest {

    @InjectMocks
    private EmployeeScheduler employeeScheduler;

    @Mock
    private EmployeeRepository employeeRepository;

    @Test
    void shouldDeleteInactiveEmployeesOlderThanTwoYears() {
        // Arrange
        LocalDate expectedDate = LocalDate.now().minusYears(2);

        // Act
        employeeScheduler.deleteInactiveEmployeesOlderThanTwoYears();

        // Assert
        verify(employeeRepository, times(1)).deleteAllInactiveBefore(expectedDate);
    }

}
