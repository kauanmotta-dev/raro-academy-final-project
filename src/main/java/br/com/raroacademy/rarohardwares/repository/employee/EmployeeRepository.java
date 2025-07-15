package br.com.raroacademy.rarohardwares.repository.employee;

import br.com.raroacademy.rarohardwares.domain.employee.entity.Employee;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaremovement.entity.HardwareMovement;
import org.springframework.cglib.core.Local;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee,Long> {
    Optional<Employee> findByCpf(String cpf);
    List<Employee> findByNameContaining(String name);

    @Modifying
    @Query("DELETE FROM Employee e WHERE e.contractTermination IS NOT NULL AND e.contractTermination < :limitDate")
    void deleteAllInactiveBefore(@Param("limitDate") LocalDate limitDate);

}
