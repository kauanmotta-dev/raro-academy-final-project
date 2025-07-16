package br.com.raroacademy.rarohardwares.service.hardware;

import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.Hardware;
import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.HardwareStatus;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.dto.*;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.entity.HardwareTypes;
import br.com.raroacademy.rarohardwares.exception.hardware.genericvalidation.StringValidation;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareRepository;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareTypesRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class HardwareTypesService {

    @Autowired
    HardwareTypesRepository hardwareTypesRepository;
    @Autowired
    HardwareRepository hardwareRepository;

    public HardwareTypesResponseDTO createHardwareType(HardwareTypesRequestDTO dto) {
        HardwareTypes entity = HardwareTypesMapper.requestDTOToHardwareTypes(dto);
        HardwareTypes created = hardwareTypesRepository.save(entity);
        HardwareTypesResponseDTO response = HardwareTypesMapper.hardwareTypesToResponseDTO(created);
        return response;
    }

    public HardwareTypesResponseDTO findHardwareTypeById (Long typeId) {
        Optional<HardwareTypes> entity = hardwareTypesRepository.findById(typeId);
        checkForHardwareTypeExistence(entity);

        HardwareTypesResponseDTO response = HardwareTypesMapper.hardwareTypesToResponseDTO(entity.get());
        return response;
    }

    public void deleteHardwareType(Long id) {
        hardwareTypesRepository.deleteById(id);
    }
    // Comentando o méto.do abaixo enquanto define-se se vamos usar PATCH ou só PUT.
//    public HardwareTypes updateHardwareTypes (Long id, HardwareTypesUpdateRequestDTO dto) {
//        Optional<HardwareTypes> entity = hardwareTypesRepository.findById(id);
//        checkForHardwareTypeExistence(entity);
//        HardwareTypes validEntity = entity.get();
//        if (dto.name() != null){
//            StringValidation.hasMinSize(dto.name(), 0);
//            validEntity.setName(dto.name());
//        }
//
//    }

    public HardwareTypesResponseDTO updateHardwareTypeById(Long id, HardwareTypesRequestDTO dto) {
        Optional<HardwareTypes> entity = hardwareTypesRepository.findById(id);
        checkForHardwareTypeExistence(entity);
        HardwareTypes validEntity = HardwareTypesMapper.requestDTOToHardwareTypes(dto);
        validEntity.setIdType(id);
        HardwareTypes updated = hardwareTypesRepository.save(validEntity);
        HardwareTypesResponseDTO response = HardwareTypesMapper.hardwareTypesToResponseDTO(updated);
        return response;
    }

    public void checkForHardwareTypeExistence (Optional<HardwareTypes> entity) {
        if (entity.isEmpty()) {
            throw new RuntimeException("The informed Hardware Type ID does not exist");
        }
    }

//    private HardwareTypesResponseDTO () {
//
//    }
//
//    public String findListHardwareTypeById(List<RequiredHardwareTypes> monthlyRequiredHardwareTypes) {
//        //Fazer depois
//    }
}
