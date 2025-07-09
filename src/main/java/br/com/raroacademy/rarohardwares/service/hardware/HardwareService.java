package br.com.raroacademy.rarohardwares.service.hardware;

import br.com.raroacademy.rarohardwares.domain.hardware.dto.HardwareRequestDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.dto.HardwareResponseDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.entity.Hardware;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HardwareService {

//    .
//    .
//   CALCULAR TEMPO DE USO
//    .
//    .

    private final HardwareRepository hardwareRepository;

    private HardwareResponseDTO responseDTO (Hardware hardware){
        return new HardwareResponseDTO(
               hardware.getSerialNumber(),
               hardware.getModel(),
               hardware.getBrand(),
               hardware.getDateAcquisition(),
               hardware.getSpecifications(),
               hardware.getUsageTime(),
               hardware.getDamaged(),
               hardware.getAvailable()
        );
    }

    public HardwareResponseDTO registerHardware (HardwareRequestDTO dto){

        Hardware hardware = new Hardware();
        hardware.setSerialNumber(dto.serialNumber());
        hardware.setModel(dto.model());
        hardware.setBrand(dto.brand());
        hardware.setDateAcquisition(dto.dateAcquisition());
        hardware.setSpecifications(dto.specifications());
        hardware.setDamaged(dto.damaged());
        hardware.setAvailable(dto.available());

        hardwareRepository.save(hardware);

        return responseDTO(hardware) ;
    }

    public HardwareResponseDTO updateHardware (String hardwareSerialNumber, Boolean available, Boolean damaged){

        Hardware hardware = hardwareRepository.findByHardwareSerialNumber(hardwareSerialNumber);
        hardware.setAvailable(available);
        hardware.setDamaged(damaged);

        hardwareRepository.save(hardware);

        return responseDTO(hardware);
    }

    public void deleteHardware (String hardwareSerialNumber){

        Hardware hardware = hardwareRepository.findByHardwareSerialNumber(hardwareSerialNumber);

        if (hardware == null){
            throw new RuntimeException("Hardware not found!");
        }

        hardwareRepository.delete(hardware);
    }

    public List<HardwareResponseDTO> findAllHardwares (){
        return hardwareRepository.findAll().stream()
                .map(this::responseDTO)
                .collect(Collectors.toList());
    }

    public HardwareResponseDTO findBySerialNumber (String hardwareSerialNumber){
        Hardware hardware = hardwareRepository.findByHardwareSerialNumber(hardwareSerialNumber);

        if(hardware == null){
            throw new RuntimeException("Hardware not found!");
        }

        return responseDTO(hardware);
    }
}