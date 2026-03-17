package br.com.raroacademy.rarohardwares.repository.hardware;

import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.Hardware;
import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.HardwareStatus;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwareshipment.identity.HardwareShipment;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.entity.HardwareTypes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface HardwareShipmentRepository extends JpaRepository<HardwareShipment, Long> {
    List<HardwareShipment> findByHardwareMovement_Id(Long hardwareMovementId);

    @Query("SELECT hs FROM HardwareShipment hs " +
            "JOIN hs.hardwareMovement hm " +
            "JOIN hs.hardware h " +
            "WHERE hm.dateTimeRequest > :sinceDate AND h.hardwareType = :hardwareType")
    List<HardwareShipment> findShipmentsForAverageStockConsumption(
            @Param("sinceDate") LocalDate sinceDate,
            @Param("hardwareType") HardwareTypes hardwareType
    );
}
