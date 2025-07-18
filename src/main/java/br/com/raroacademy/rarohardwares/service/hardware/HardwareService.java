package br.com.raroacademy.rarohardwares.service.hardware;

import br.com.raroacademy.rarohardwares.domain.hardware.hardware.dto.HardwareRequestDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardware.dto.HardwareResponseDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.Hardware;
import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.HardwareStatus;
import br.com.raroacademy.rarohardwares.domain.hardware.hardware.mapper.HardwareMapper;
import br.com.raroacademy.rarohardwares.exceptions.hardware.HardwareNotFoundException;
import br.com.raroacademy.rarohardwares.exceptions.hardware.HardwareStatusException;
import br.com.raroacademy.rarohardwares.exceptions.hardware.HardwareValidationException;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Stack;
import java.util.stream.Collectors;

import static br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.HardwareStatus.*;

@Service
@RequiredArgsConstructor
public class HardwareService {

//    .
//    .
//   CALCULAR TEMPO DE USO
//    .
//    .

    private final HardwareRepository hardwareRepository;
    private final HardwareMapper mapper;

    private HardwareResponseDTO responseDTO (Hardware hardware){
        return mapper.toResponse(hardware);
    }

    public HardwareResponseDTO registerHardware (HardwareRequestDTO dto){

        Hardware hardware = new Hardware();
        hardware.setSerialNumber(dto.serialNumber());
        hardware.setModel(dto.model());
        hardware.setBrand(dto.brand());
        hardware.setDateAcquisition(dto.dateAcquisition());
        hardware.setSpecifications(dto.specifications());
        hardware.setStatus(dto.status());

        if (hardwareRepository.existsById(dto.serialNumber())) {
            throw new HardwareValidationException("Hardware with serial number " + dto.serialNumber() + " already exists.");
        }

        hardwareRepository.save(hardware);

        return responseDTO(hardware) ;
    }

    public List<HardwareResponseDTO> updateHardware (List<String> hardwareSerialNumber, HardwareStatus status){

        List<Hardware> hardwares = hardwareRepository.findBySerialNumberIn(hardwareSerialNumber);

        if (hardwares.isEmpty()){
            throw new HardwareNotFoundException("Hardware not Found!");
        }

        if (status == null) {
            throw new HardwareValidationException("Hardware status must be provided.");
        }

        hardwares.forEach(hardware -> {
            hardware.setStatus(status);
        });

        hardwareRepository.saveAll(hardwares);

        return hardwares.stream().map(this::responseDTO).toList();
    }

    public void deleteHardware (List<String> hardwareSerialNumber){

        if (hardwareSerialNumber == null || hardwareSerialNumber.isEmpty()) {
            throw new HardwareValidationException("No serials provided for deletion.");
        }

        List<Hardware> hardwares = hardwareRepository.findBySerialNumberIn(hardwareSerialNumber);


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

        if (hardwareSerialNumber == null || hardwareSerialNumber.isEmpty()) {
            throw new HardwareValidationException("Serial list cannot be empty.");
        }

        List<Hardware> hardwares = hardwareRepository.findBySerialNumberIn(hardwareSerialNumber);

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

    public List<HardwareResponseDTO> findByHardwareStatus(HardwareStatus status){

        if (status != AVAILABLE &&
            status != UNAVAILABLE &&
            status != MAINTENANCE &&
            status != DAMAGED &&
            status != UNDERGOING_SECURITY_CERTIFICATION){
            throw new HardwareStatusException("Hardware Status is invalid!");
        }

        List<Hardware> hardwares = hardwareRepository.findByStatus(status);

        return hardwares.stream().map(mapper::toResponse).toList();
    }
}