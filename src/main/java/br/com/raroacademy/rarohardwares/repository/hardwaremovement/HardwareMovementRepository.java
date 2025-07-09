package br.com.raroacademy.rarohardwares.repository.hardwaremovement;

import br.com.raroacademy.rarohardwares.domain.hardwaremovement.entity.HardwareMovement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HardwareMovementRepository extends JpaRepository<HardwareMovement, Long> {

    List<HardwareMovement> findByEmployeeId (String EmployeeId);
    List<HardwareMovement> findByHardwareId (List<String> HardwareSerialNumber);
}
