package br.com.raroacademy.rarohardwares.repository.hardware;

import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.Hardware;
import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.HardwareStatus;
import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.HardwareStatus;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.entity.HardwareTypes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface HardwareRepository extends JpaRepository<Hardware, String> {

    List<Hardware> findBySerialNumber(List<String> serial);

    List<Hardware> findById_type_IdTypeAndStatus(Long hardwareTypeId, HardwareStatus status);

    List<Hardware> findById_type_IdType(Long hardwareTypeId);

    long countByIdType_IdTypeAndStatus(Long typeId, HardwareStatus status);

    long countByIdType_IdType(Long typeId);

    List<Hardware> findByDateAcquisitionAfterAndIdType(LocalDate date, HardwareTypes hardwareType);
    List<Hardware> findBySerialNumberIn(List<String> serial_number);
    List<Hardware> findByStatus(HardwareStatus status);
}
