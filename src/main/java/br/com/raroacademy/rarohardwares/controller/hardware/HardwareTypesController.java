package br.com.raroacademy.rarohardwares.controller.hardware;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.dto.HardwareTypesRequestDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.dto.HardwareTypesResponseDTO;
import br.com.raroacademy.rarohardwares.service.hardware.HardwareTypesService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/hardware-types")
@RequiredArgsConstructor
public class HardwareTypesController {

    private final HardwareTypesService hardwareTypesService;

    @PostMapping
    public ResponseEntity<HardwareTypesResponseDTO> createNewHardwareType (@RequestBody @Valid HardwareTypesRequestDTO dto) {
        HardwareTypesResponseDTO response = hardwareTypesService.createHardwareType(dto);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PutMapping("/{ID_type}")
    public ResponseEntity<HardwareTypesResponseDTO> updateHardwareType (@PathVariable Long ID_type,@RequestBody @Valid HardwareTypesRequestDTO dto) {
        HardwareTypesResponseDTO response = hardwareTypesService.updateHardwareTypeById(ID_type, dto);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{ID_type}")
    public ResponseEntity<Void> deleteHardwareType(@PathVariable Long ID_type) {
        hardwareTypesService.deleteHardwareType(ID_type);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{ID_type}")
    public ResponseEntity<HardwareTypesResponseDTO> getHardwareType(@PathVariable Long ID_type) {
        HardwareTypesResponseDTO hardwareType = hardwareTypesService.findHardwareTypeById(ID_type);
        return ResponseEntity.ok(hardwareType);
    }

}
