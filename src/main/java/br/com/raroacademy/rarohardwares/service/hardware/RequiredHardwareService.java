package br.com.raroacademy.rarohardwares.service.hardware;

import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.dto.HardwareTypesMapper;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.dto.HardwareTypesRequestDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.dto.HardwareTypesResponseDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.entity.HardwareTypes;
import br.com.raroacademy.rarohardwares.domain.hardware.requiredhardware.dto.RequiredHardwareMapper;
import br.com.raroacademy.rarohardwares.domain.hardware.requiredhardware.dto.RequiredHardwareRequestDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.requiredhardware.dto.RequiredHardwareResponseDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.requiredhardware.entity.RequiredHardware;
import br.com.raroacademy.rarohardwares.exceptions.hardware.RequiredHardwareNotFoundException;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareRepository;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareTypesRepository;
import br.com.raroacademy.rarohardwares.repository.hardware.RequiredHardwareRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class RequiredHardwareService {

    private final RequiredHardwareRepository requiredHardwareRepository;
    private final RequiredHardwareMapper requiredHardwareMapper;


    public RequiredHardwareResponseDTO createRequiredHardware(RequiredHardwareRequestDTO dto) {
        log.info("Creating a new RequiredHardware with data: {}", dto);

        RequiredHardware entity = requiredHardwareMapper.requestDTOToRequiredHardware(dto);
        requiredHardwareRepository.save(entity);
        RequiredHardwareResponseDTO response = requiredHardwareMapper.requiredHardwareToResponseDTO(entity);
        log.info("RequiredHardware created with ID: {}", response.idRequiredHardware());
        return response;
    }

    public RequiredHardwareResponseDTO findRequiredHardwareById(Long typeId) {
        log.info("Searching RequiredHardware with ID: {}", typeId);

        Optional<RequiredHardware> entity = requiredHardwareRepository.findById(typeId);
        checkForRequiredHardwareExistence(entity);

        RequiredHardwareResponseDTO response = requiredHardwareMapper.requiredHardwareToResponseDTO(entity.get());

        log.info("RequiredHardware found with ID: {}", typeId);
        return response;
    }

    public void deleteRequiredHardware(Long id) {
        log.info("Deleting RequiredHardware with ID: {}", id);
        requiredHardwareRepository.deleteById(id);
        log.info("RequiredHardware deleted with ID: {}", id);
    }

    public RequiredHardwareResponseDTO updateRequiredHardware(Long id, RequiredHardwareRequestDTO dto) {
        log.info("Updating RequiredHardware with ID: {}", id);

        Optional<RequiredHardware> entity = requiredHardwareRepository.findById(id);
        checkForRequiredHardwareExistence(entity);
        RequiredHardware validEntity = requiredHardwareMapper.requestDTOToRequiredHardware(dto);
        validEntity.setIdRequiredHardware(id);
        RequiredHardware updated = requiredHardwareRepository.save(validEntity);
        RequiredHardwareResponseDTO response = requiredHardwareMapper.requiredHardwareToResponseDTO(updated);

        log.info("RequiredHardware updated with ID: {}", id);
        return response;
    }

    public void checkForRequiredHardwareExistence(Optional<RequiredHardware> entity) {
        if (entity.isEmpty()) {
            log.error("Required Hardware not found!");
            throw new RequiredHardwareNotFoundException("The informed Required Hardware ID does not exist");
        }
    }
}
