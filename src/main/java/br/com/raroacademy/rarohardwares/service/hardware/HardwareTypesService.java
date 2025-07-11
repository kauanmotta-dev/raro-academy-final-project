package br.com.raroacademy.rarohardwares.service.hardware;

import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.Hardware;
import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.HardwareStatus;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.dto.HardwareAvailabilityResponseDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.dto.HardwareTypesRequestDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.dto.HardwareTypesResponseDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.entity.HardwareTypes;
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

    public HardwareTypesResponseDTO createHardwareType (HardwareTypesRequestDTO dto) {
        HardwareTypes entity = new HardwareTypes();
        entity.setName(dto.name());
        entity.setMinimum_stock(dto.minimumStock());

        var created = hardwareTypesRepository.save(entity);
        var response = new HardwareTypesResponseDTO(created.getId_type(), entity.getName(), entity.getMinimum_stock());
        return response;
    }

    public HardwareAvailabilityResponseDTO findAvailableHardwareTypeAmount (Long hardwareTypeId) {
        Optional<HardwareTypes> hardwareTypes = hardwareTypesRepository.findById(hardwareTypeId);
        if (hardwareTypes.isEmpty()) {
            throw new RuntimeException("The informed Hardware Type ID does not exist");
        }

        List<Hardware> availableHardware = hardwareRepository.findById_type_IdAndStatus(hardwareTypeId, HardwareStatus.AVAILABLE);
        List<String> availableHardwaresById = availableHardware.stream().map((hardware)->hardware.getSerialNumber()).toList(); // OBS.: SERIAL NUMBER NÃO É UMA CHAVE PRIMÁRIA! Tem que mudar a tabela no arquivo Hardware.java pra ficar em linha com o MER. (O número de série identifica um equipamento dentro de uma fabricante, mas como vários equipamentos diferentes são armazenados na tabela Hardware, nada impede que duas fabricantes criem equipamentos com o mesmo número de série)
        HardwareAvailabilityResponseDTO response = new HardwareAvailabilityResponseDTO(availableHardware.size(), hardwareTypes.get(), availableHardwaresById);
        return response;

    }

}
