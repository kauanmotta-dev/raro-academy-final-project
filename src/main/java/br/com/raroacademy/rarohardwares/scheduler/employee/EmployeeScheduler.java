package br.com.raroacademy.rarohardwares.scheduler.employee;

import br.com.raroacademy.rarohardwares.repository.employee.EmployeeRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class EmployeeScheduler {

    private final EmployeeRepository employeeRepository;

    @Scheduled(cron = "0 0 0 * * MON")
    @Transactional
    public void deleteInactiveEmployeesOlderThanTwoYears() {
        LocalDate twoYearsAgo = LocalDate.now().minusYears(2);
        employeeRepository.deleteAllInactiveBefore(twoYearsAgo);
    }
}
