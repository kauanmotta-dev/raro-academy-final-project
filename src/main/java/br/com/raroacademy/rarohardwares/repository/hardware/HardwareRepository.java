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

    //List<Hardware> findBySerialNumber(List<String> serialNumber);

    List<Hardware> findByIdType_IdTypeAndStatus(Long hardwareTypeId, HardwareStatus status);

    List<Hardware> findByIdType_IdType(Long hardwareTypeId);

    long countByIdType_IdTypeAndStatus(Long typeId, HardwareStatus status);

    long countByIdType_IdTypeAndStatusIn(Long typeId, List<HardwareStatus> status);

    long countByIdType_IdType(Long typeId);

    List<Hardware> findByDateAcquisitionAfterAndIdType(LocalDate date, HardwareTypes hardwareType);

    List<Hardware> findByStatus(HardwareStatus status);

    List<Hardware> findByPurchaseDateAfterAndIdType(LocalDate date, HardwareTypes idType);

}
