package br.com.raroacademy.rarohardwares.repository.hardware;

import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.entity.HardwareTypes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HardwareTypesRepository extends JpaRepository<HardwareTypes, Long> {
}
