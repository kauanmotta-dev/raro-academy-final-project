package br.com.raroacademy.rarohardwares.repository.hardwareregistration;

import br.com.raroacademy.rarohardwares.domain.hardwareregistration.identity.HardwareRegistration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HardwareRegistrationRepository extends JpaRepository<HardwareRegistration, Long> {

    List<HardwareRegistration> findBySerialNumber(String serial);
    List<HardwareRegistration> findByName(String Name);
}
