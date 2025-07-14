package br.com.raroacademy.rarohardwares.repository.hardware;

import br.com.raroacademy.rarohardwares.domain.hardware.requiredhardware.entity.RequiredHardware;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RequiredHardwareRepository extends JpaRepository<RequiredHardware, Long> {
    List<RequiredHardware> findByIdEmployeeIn(List<Long> employeeIds);
}
