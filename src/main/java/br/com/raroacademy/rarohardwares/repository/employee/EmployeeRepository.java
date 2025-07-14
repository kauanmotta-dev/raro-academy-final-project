package br.com.raroacademy.rarohardwares.repository.employee;

import br.com.raroacademy.rarohardwares.domain.employee.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, String> {
    Optional<Employee> findByCPF (String cpf);
}
