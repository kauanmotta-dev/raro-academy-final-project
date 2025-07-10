package br.com.raroacademy.rarohardwares.repository.hardware;

import br.com.raroacademy.rarohardwares.domain.hardware.hardwaremovement.entity.HardwareMovement;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwareshipment.identity.HardwareShipment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HardwareShipmentRepository extends JpaRepository<HardwareShipment, Long> {

    List<HardwareShipment> findBySerialNumber(String serial);
    Optional<HardwareShipment> findByHardwareMovement(HardwareMovement hardwareMovement);
}
