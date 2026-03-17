package br.com.raroacademy.rarohardwares.repository.hardware;

import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.Hardware;
import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.HardwareStatus;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.entity.HardwareTypes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface HardwareRepository extends JpaRepository<Hardware, String> {

    List<Hardware> findBySerialNumberIn(List<String> serial_number);

    List<Hardware> findByHardwareType_IdTypeAndStatus(Long hardwareTypeId, HardwareStatus status);

    long countByHardwareType_IdTypeAndStatusIn(Long typeId, List<HardwareStatus> status);

    long countByHardwareType_IdType(Long typeId);

    List<Hardware> findByStatus(HardwareStatus status);

    List<Hardware> findByPurchaseDateAfterAndHardwareType(LocalDate date, HardwareTypes hardwareType);

}
