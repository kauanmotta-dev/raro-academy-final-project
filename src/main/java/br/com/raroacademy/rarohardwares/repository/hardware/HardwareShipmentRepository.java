package br.com.raroacademy.rarohardwares.repository.hardware;

import br.com.raroacademy.rarohardwares.domain.hardware.hardwareshipment.identity.HardwareShipment;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.entity.HardwareTypes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface HardwareShipmentRepository extends JpaRepository<HardwareShipment, Long> {
    List<HardwareShipment> findByHardwareMovement_Id(Long hardwareMovementId);
    List<HardwareShipment> findDistinctByHardware_IdType_IdTypeAndHardwareShippingAfter(Long typeId, LocalDate date);

    @Query("SELECT hs FROM HardwareShipment hs " +
            "JOIN hs.hardwareMovement hm " +
            "JOIN hs.hardware h " +
            "JOIN h.idType ht " + // 'ht' representa a entidade HardwareTypes
            "WHERE hm.dateTimeRequest > :dataLimite AND ht.idType = :tipoHardwareId")
    List<HardwareShipment> findShipmentsForAverageStockConsumption(
            LocalDateTime dateTimeRequest,
            HardwareTypes hardwareType
    );
}
