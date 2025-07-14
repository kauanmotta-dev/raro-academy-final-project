package br.com.raroacademy.rarohardwares.service.hardware;

import br.com.raroacademy.rarohardwares.domain.hardware.hardware.dto.HardwareRequestDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardware.dto.HardwareResponseDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.Hardware;
import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.HardwareStatus;
import br.com.raroacademy.rarohardwares.exception.hardware.HardwareNotFoundException;
import br.com.raroacademy.rarohardwares.exception.hardware.HardwareValidationException;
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
//    encontrar por status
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
               hardware.getStatus()
        );
    }

    public HardwareResponseDTO registerHardware (HardwareRequestDTO dto){

        Hardware hardware = new Hardware();
        hardware.setSerialNumber(dto.serialNumber());
        hardware.setModel(dto.model());
        hardware.setBrand(dto.brand());
        hardware.setDateAcquisition(dto.dateAcquisition());
        hardware.setSpecifications(dto.specifications());
        hardware.setStatus(dto.status());

        hardwareRepository.save(hardware);

        return responseDTO(hardware) ;
    }

    public List<HardwareResponseDTO> updateHardware (List<String> hardwareSerialNumber, HardwareStatus status){

        List<Hardware> hardwares = hardwareRepository.findBySerialNumber(hardwareSerialNumber);

        if (hardwares.isEmpty()){
            throw new HardwareNotFoundException("Hardware not Found!");
        }

        hardwares.forEach(hardware -> {
            hardware.setStatus(status);
        });

        hardwareRepository.saveAll(hardwares);

        return hardwares.stream().map(this::responseDTO).toList();
    }

    public void deleteHardware (List<String> hardwareSerialNumber){

        List<Hardware> hardwares = hardwareRepository.findBySerialNumber(hardwareSerialNumber);

        List<String> foundSerials = hardwares.stream()
                .map(Hardware::getSerialNumber)
                .toList();

        List<String> notFoundSerials = hardwareSerialNumber.stream()
                .filter(serial -> !foundSerials.contains(serial))
                .toList();

        if (!notFoundSerials.isEmpty()) {
            StringBuilder errorMessage = new StringBuilder("Hardwares not found:\n");
            notFoundSerials.forEach(serial -> errorMessage.append("- " + serial + "\n"));
            throw new HardwareNotFoundException(errorMessage.toString());
        }

        hardwareRepository.deleteAll(hardwares);
    }

    public List<HardwareResponseDTO> findAllHardwares (){
        return hardwareRepository.findAll().stream()
                .map(this::responseDTO)
                .collect(Collectors.toList());
    }

    public List<HardwareResponseDTO> findBySerialNumber (List<String> hardwareSerialNumber){
        List<Hardware> hardwares = hardwareRepository.findBySerialNumber(hardwareSerialNumber);

        List<String> foundSerials = hardwares.stream()
                .map(Hardware::getSerialNumber)
                .toList();

        List<String> notFoundSerials = hardwareSerialNumber.stream()
                .filter(serial -> !foundSerials.contains(serial))
                .toList();

        if(!notFoundSerials.isEmpty()){
            StringBuilder errorMessage = new StringBuilder("Hardwares not found:\n");
            notFoundSerials.forEach(serial -> errorMessage.append("- " + serial + "\n"));
            throw new HardwareValidationException(errorMessage.toString());

        }

        return hardwares.stream().map(this::responseDTO).toList();
    }
}