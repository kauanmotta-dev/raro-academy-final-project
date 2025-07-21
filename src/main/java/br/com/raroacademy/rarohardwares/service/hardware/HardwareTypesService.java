package br.com.raroacademy.rarohardwares.service.hardware;

import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.dto.HardwareTypesMapper;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.dto.HardwareTypesRequestDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.dto.HardwareTypesResponseDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.entity.HardwareTypes;
import br.com.raroacademy.rarohardwares.exception.hardware.HardwareTypeNotFoundException;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareRepository;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareTypesRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class HardwareTypesService {

    private final HardwareTypesRepository hardwareTypesRepository;
    private final HardwareRepository hardwareRepository;

    public HardwareTypesResponseDTO createHardwareType(HardwareTypesRequestDTO dto) {
        log.info("Starting hardware type creation process");
        HardwareTypes entity = HardwareTypesMapper.requestDTOToHardwareTypes(dto);
        HardwareTypes created = hardwareTypesRepository.save(entity);
        HardwareTypesResponseDTO response = HardwareTypesMapper.hardwareTypesToResponseDTO(created);

        log.info("Hardware type created successfully with ID {}", created.getIdType());
        return response;
    }

    public HardwareTypesResponseDTO findHardwareTypeById(Long typeId) {
        log.info("Searching hardware type by ID {}", typeId);

        Optional<HardwareTypes> entity = hardwareTypesRepository.findById(typeId);
        checkForHardwareTypeExistence(entity);

        HardwareTypesResponseDTO response = HardwareTypesMapper.hardwareTypesToResponseDTO(entity.get());
        log.info("Hardware type with ID {} found successfully", typeId);
        return response;
    }

    public void deleteHardwareType(Long id) {
        log.info("Attempting to delete hardware type with ID {}", id);
        hardwareTypesRepository.deleteById(id);
        log.info("Hardware type with ID {} deleted successfully", id);
    }

    public HardwareTypesResponseDTO updateHardwareTypeById(Long id, HardwareTypesRequestDTO dto) {
        log.info("Updating hardware type with ID {}", id);

        Optional<HardwareTypes> entity = hardwareTypesRepository.findById(id);
        checkForHardwareTypeExistence(entity);
        HardwareTypes validEntity = HardwareTypesMapper.requestDTOToHardwareTypes(dto);
        validEntity.setIdType(id);
        HardwareTypes updated = hardwareTypesRepository.save(validEntity);
        HardwareTypesResponseDTO response = HardwareTypesMapper.hardwareTypesToResponseDTO(updated);

        log.info("Hardware type with ID {} updated successfully", id);
        return response;
    }

    public void checkForHardwareTypeExistence(Optional<HardwareTypes> entity) {

        if (entity.isEmpty()) {
            log.error("Hardware type not found for the provided ID");
            throw new HardwareTypeNotFoundException("The informed Hardware Type ID does not exist");
        }
    }
}
