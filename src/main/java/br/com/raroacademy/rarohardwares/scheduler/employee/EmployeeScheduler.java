package br.com.raroacademy.rarohardwares.scheduler.employee;

import br.com.raroacademy.rarohardwares.repository.employee.EmployeeRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
@Slf4j
public class EmployeeScheduler {

    private final EmployeeRepository employeeRepository;

    @Scheduled(cron = "0 0 0 * * MON")
    @Transactional
    public void deleteInactiveEmployeesOlderThanTwoYears() {
        LocalDate twoYearsAgo = LocalDate.now().minusYears(2);
        try {
            employeeRepository.deleteAllInactiveBefore(twoYearsAgo);
            log.info("Inactive employees before {} were successfully deleted.", twoYearsAgo);
        } catch (Exception e) {
            log.error("Failed to delete inactive employees before {}: {}", twoYearsAgo, e.getMessage(), e);
        }
    }
}
