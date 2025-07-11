package br.com.raroacademy.rarohardwares.repository.hardware;

import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.Hardware;
import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.HardwareStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HardwareRepository extends JpaRepository<Hardware, String> {

    List<Hardware> findBySerialNumber(List<String> serial);

    List<Hardware> findById_type_IdAndStatus(Long hardwareTypeId, HardwareStatus status);

}
