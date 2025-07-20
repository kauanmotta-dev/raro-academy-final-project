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
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Stack;
import java.util.stream.Collectors;

import static br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.HardwareStatus.*;

@Slf4j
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
    private final HardwareMapper mapper;

    private HardwareResponseDTO responseDTO (Hardware hardware){
        return mapper.toResponse(hardware);
    }

    public HardwareResponseDTO registerHardware (HardwareRequestDTO dto){
        log.info("Starting Hardware registration");

        if (hardwareRepository.existsById(dto.serialNumber())) {
            log.error("Hardware with serial number {} already exists.", dto.serialNumber());
            throw new HardwareValidationException("Hardware with serial number " + dto.serialNumber() + " already exists.");
        }

        Hardware hardware = new Hardware();
        hardware.setSerialNumber(dto.serialNumber());
        hardware.setModel(dto.model());
        hardware.setBrand(dto.brand());
        hardware.setDateAcquisition(dto.dateAcquisition());
        hardware.setSpecifications(dto.specifications());
        hardware.setStatus(dto.status());

        hardwareRepository.save(hardware);
        log.info("Hardware {} registered successfully.", hardware.getSerialNumber());

        return responseDTO(hardware) ;
    }

    public List<HardwareResponseDTO> updateHardware (List<String> hardwareSerialNumber, HardwareStatus status){
        log.info("Updating status for {} hardware(s) to {}", hardwareSerialNumber.size(), status);

        List<Hardware> hardwares = hardwareRepository.findBySerialNumberIn(hardwareSerialNumber);

        if (hardwares.isEmpty()){
            log.error("No hardware found for the provided serial numbers: {}", hardwareSerialNumber);
            throw new HardwareNotFoundException("Hardware not Found!");
        }

        if (status == null) {
            log.warn("No hardware found for the provided serial numbers: {}", hardwareSerialNumber);
            throw new HardwareValidationException("Hardware status must be provided.");
        }

        hardwares.forEach(hardware -> {
            log.debug("Changing status of hardware {} from {} to {}", hardware.getSerialNumber(), hardware.getStatus(), status);
            hardware.setStatus(status);
        });

        hardwareRepository.saveAll(hardwares);
        log.info("Hardware status updated successfully.");

        return hardwares.stream().map(this::responseDTO).toList();
    }

    public void deleteHardware (List<String> hardwareSerialNumber){
        log.info("Requested deletion for {} hardware(s).", hardwareSerialNumber == null ? 0 : hardwareSerialNumber.size());

        if (hardwareSerialNumber == null || hardwareSerialNumber.isEmpty()) {
            log.error("Serial number list is empty.");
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
            log.warn("The following hardware(s) were not found and will not be deleted: {}", notFoundSerials);
            StringBuilder errorMessage = new StringBuilder("Hardwares not found:\n");
            notFoundSerials.forEach(serial -> errorMessage.append("- " + serial + "\n"));
            throw new HardwareNotFoundException(errorMessage.toString());
        }

        hardwareRepository.deleteAll(hardwares);
        log.info("Successfully deleted hardware(s): {}", foundSerials);
    }

    public List<HardwareResponseDTO> findAllHardwares (){
        log.info("Fetching all registered hardware.");
        return hardwareRepository.findAll().stream()
                .map(this::responseDTO)
                .collect(Collectors.toList());
    }

    public List<HardwareResponseDTO> findBySerialNumber (List<String> hardwareSerialNumber){
        log.info("Searching hardware by serial numbers: {}", hardwareSerialNumber);

        if (hardwareSerialNumber == null || hardwareSerialNumber.isEmpty()) {
            log.error("Serial number list is empty.");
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
            log.warn("The following serial numbers were not found: {}", notFoundSerials);
            StringBuilder errorMessage = new StringBuilder("Hardwares not found:\n");
            notFoundSerials.forEach(serial -> errorMessage.append("- " + serial + "\n"));
            throw new HardwareValidationException(errorMessage.toString());

        }
        log.info("All requested hardware(s) were successfully found.");
        return hardwares.stream().map(this::responseDTO).toList();
    }

    public List<HardwareResponseDTO> findByHardwareStatus(HardwareStatus status){
        log.info("Fetching hardware by status: {}", status);

        if (status != AVAILABLE &&
            status != UNAVAILABLE &&
            status != MAINTENANCE &&
            status != DAMAGED &&
            status != UNDERGOING_SECURITY_CERTIFICATION){
            throw new HardwareStatusException("Hardware Status is invalid!");
        }

        List<Hardware> hardwares = hardwareRepository.findByStatus(status);
        log.info("Found {} hardware(s) with status {}", hardwares.size(), status);

        return hardwares.stream().map(mapper::toResponse).toList();
    }
}