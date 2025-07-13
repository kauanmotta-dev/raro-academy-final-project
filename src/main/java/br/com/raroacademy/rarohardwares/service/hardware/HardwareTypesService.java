package br.com.raroacademy.rarohardwares.service.hardware;

import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.Hardware;
import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.HardwareStatus;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.dto.*;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.entity.HardwareTypes;
import br.com.raroacademy.rarohardwares.exception.hardware.genericvalidation.StringValidation;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareRepository;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareTypesRepository;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Optional;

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

    // Mover isso para InventoryManagerService
    public HardwareAvailabilityResponseDTO findAvailableHardwareTypeAmount (Long hardwareTypeId) {
        Optional<HardwareTypes> entity = hardwareTypesRepository.findById(hardwareTypeId);
        checkForHardwareTypeExistence(entity);

        List<Hardware> availableHardware = hardwareRepository.findById_type_IdAndStatus(hardwareTypeId, HardwareStatus.AVAILABLE);
        List<String> availableHardwaresById = availableHardware.stream().map((hardware)->hardware.getSerialNumber()).toList(); // OBS.: SERIAL NUMBER NÃO É UMA CHAVE PRIMÁRIA! Tem que mudar a tabela no arquivo Hardware.java pra ficar em linha com o MER. (O número de série identifica um equipamento dentro de uma fabricante, mas como vários equipamentos diferentes são armazenados na tabela Hardware, nada impede que duas fabricantes criem equipamentos com o mesmo número de série)
        HardwareAvailabilityResponseDTO response = new HardwareAvailabilityResponseDTO(availableHardware.size(), entity.get(), availableHardwaresById);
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
        validEntity.setId_type(id);
        HardwareTypes updated = hardwareTypesRepository.save(validEntity);
        HardwareTypesResponseDTO response = HardwareTypesMapper.hardwareTypesToResponseDTO(updated);
        return response;
    }

    private void checkForHardwareTypeExistence (Optional<HardwareTypes> entity) {
        if (entity.isEmpty()) {
            throw new RuntimeException("The informed Hardware Type ID does not exist");
        }
    }

    private HardwareTypesResponseDTO () {

    }

    public String findListHardwareTypeById(List<RequiredHardwareTypes> monthlyRequiredHardwareTypes) {
        //Fazer depois
    }
}
