package br.com.raroacademy.rarohardwares.service.hardware;

import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.dto.HardwareTypesMapper;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.dto.HardwareTypesRequestDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.dto.HardwareTypesResponseDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.entity.HardwareTypes;
import br.com.raroacademy.rarohardwares.domain.hardware.requiredhardware.dto.RequiredHardwareMapper;
import br.com.raroacademy.rarohardwares.domain.hardware.requiredhardware.dto.RequiredHardwareRequestDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.requiredhardware.dto.RequiredHardwareResponseDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.requiredhardware.entity.RequiredHardware;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareRepository;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareTypesRepository;
import br.com.raroacademy.rarohardwares.repository.hardware.RequiredHardwareRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class RequiredHardwareService {

    @Autowired
    RequiredHardwareRepository requiredHardwareRepository;

    public RequiredHardwareResponseDTO createRequiredHardware(RequiredHardwareRequestDTO dto) {
        RequiredHardware entity = RequiredHardwareMapper.requestDTOToRequiredHardware(dto);
        RequiredHardware created = requiredHardwareRepository.save(entity);
        RequiredHardwareResponseDTO response = RequiredHardwareMapper.requiredHardwareToResponseDTO(created);
        return response;
    }

    public RequiredHardwareResponseDTO findRequiredHardwareById(Long typeId) {
        Optional<RequiredHardware> entity = requiredHardwareRepository.findById(typeId);
        checkForRequiredHardwareExistence(entity);

        RequiredHardwareResponseDTO response = RequiredHardwareMapper.requiredHardwareToResponseDTO(entity.get());
        return response;
    }

    public void deleteRequiredHardware(Long id) {
        requiredHardwareRepository.deleteById(id);
    }

    public RequiredHardwareResponseDTO updateRequiredHardware(Long id, RequiredHardwareRequestDTO dto) {
        Optional<RequiredHardware> entity = requiredHardwareRepository.findById(id);
        checkForRequiredHardwareExistence(entity);
        RequiredHardware validEntity = RequiredHardwareMapper.requestDTOToRequiredHardware(dto);
        validEntity.setIdRequiredHardware(id);
        RequiredHardware updated = requiredHardwareRepository.save(validEntity);
        RequiredHardwareResponseDTO response = RequiredHardwareMapper.requiredHardwareToResponseDTO(updated);
        return response;
    }

    public void checkForRequiredHardwareExistence(Optional<RequiredHardware> entity) {
        if (entity.isEmpty()) {
            throw new RuntimeException("The informed Required Hardware ID does not exist");
        }
    }
}
