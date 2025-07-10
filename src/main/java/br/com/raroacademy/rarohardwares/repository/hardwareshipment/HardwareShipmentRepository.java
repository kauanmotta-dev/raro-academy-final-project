package br.com.raroacademy.rarohardwares.repository.hardwareshipment;

import br.com.raroacademy.rarohardwares.domain.hardware.hardwareshipment.identity.HardwareShipment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HardwareShipmentRepository extends JpaRepository<HardwareShipment, Long> {

    List<HardwareShipment> findBySerialNumber(String serial);
    List<HardwareShipment> findByName(String Name);
}
