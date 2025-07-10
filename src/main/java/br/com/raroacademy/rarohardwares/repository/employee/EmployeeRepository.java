package br.com.raroacademy.rarohardwares.repository.employee;

import br.com.raroacademy.rarohardwares.domain.employee.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRepository extends JpaRepository<Employee, String> {
    Employee findByCPF (String cpf);
}
