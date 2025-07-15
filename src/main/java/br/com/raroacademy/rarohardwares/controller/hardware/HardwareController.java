package br.com.raroacademy.rarohardwares.controller.hardware;

import br.com.raroacademy.rarohardwares.domain.hardware.hardware.dto.HardwareRequestDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardware.dto.HardwareResponseDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.HardwareStatus;
import br.com.raroacademy.rarohardwares.service.hardware.HardwareService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/hardwares")
@RequiredArgsConstructor
public class HardwareController {

    private final HardwareService hardwareService;

    @PostMapping
    public ResponseEntity<HardwareResponseDTO> register(@RequestBody @Valid HardwareRequestDTO dto) {
        HardwareResponseDTO response = hardwareService.registerHardware(dto);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/status")
    public ResponseEntity<List<HardwareResponseDTO>> updateStatus(
            @RequestParam @NotEmpty List<String> serials,
            @RequestParam HardwareStatus status
    ) {
        List<HardwareResponseDTO> updated = hardwareService.updateHardware(serials, status);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping
    public ResponseEntity<Void> delete(@RequestBody @NotEmpty List<String> serials) {
        hardwareService.deleteHardware(serials);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<HardwareResponseDTO>> findAll() {
        return ResponseEntity.ok(hardwareService.findAllHardwares());
    }

    @GetMapping("/by-serials")
    public ResponseEntity<List<HardwareResponseDTO>> findBySerials(
            @RequestParam @NotEmpty List<String> serials
    ) {
        return ResponseEntity.ok(hardwareService.findBySerialNumber(serials));
    }
}
