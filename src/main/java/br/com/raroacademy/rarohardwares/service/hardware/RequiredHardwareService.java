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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RequiredHardwareService {

    private final RequiredHardwareRepository requiredHardwareRepository;
    private final RequiredHardwareMapper requiredHardwareMapper;


    public RequiredHardwareResponseDTO createRequiredHardware(RequiredHardwareRequestDTO dto) {
        RequiredHardware entity = requiredHardwareMapper.requestDTOToRequiredHardware(dto);
        requiredHardwareRepository.save(entity);
        RequiredHardwareResponseDTO response = requiredHardwareMapper.requiredHardwareToResponseDTO(entity);
        return response;
    }

    public RequiredHardwareResponseDTO findRequiredHardwareById(Long typeId) {
        Optional<RequiredHardware> entity = requiredHardwareRepository.findById(typeId);
        checkForRequiredHardwareExistence(entity);

        RequiredHardwareResponseDTO response = requiredHardwareMapper.requiredHardwareToResponseDTO(entity.get());
        return response;
    }

    public void deleteRequiredHardware(Long id) {
        requiredHardwareRepository.deleteById(id);
    }

    public RequiredHardwareResponseDTO updateRequiredHardware(Long id, RequiredHardwareRequestDTO dto) {
        Optional<RequiredHardware> entity = requiredHardwareRepository.findById(id);
        checkForRequiredHardwareExistence(entity);
        RequiredHardware validEntity = requiredHardwareMapper.requestDTOToRequiredHardware(dto);
        validEntity.setIdRequiredHardware(id);
        RequiredHardware updated = requiredHardwareRepository.save(validEntity);
        RequiredHardwareResponseDTO response = requiredHardwareMapper.requiredHardwareToResponseDTO(updated);
        return response;
    }

    public void checkForRequiredHardwareExistence(Optional<RequiredHardware> entity) {
        if (entity.isEmpty()) {
            throw new RequiredHardwareNotFoundException("The informed Required Hardware ID does not exist");
        }
    }
}
