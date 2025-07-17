package br.com.raroacademy.rarohardwares.controller.hardware;

import br.com.raroacademy.rarohardwares.domain.hardware.requiredhardware.dto.RequiredHardwareRequestDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.requiredhardware.dto.RequiredHardwareResponseDTO;
import br.com.raroacademy.rarohardwares.service.hardware.RequiredHardwareService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/required-hardware")

public class RequiredHardwareController {
    @Autowired
    private RequiredHardwareService requiredHardwareService;

    @GetMapping("/{requiredHardwareId}")
    public ResponseEntity<RequiredHardwareResponseDTO> findRequiredHardwareById(@PathVariable Long requiredHardwareId) {
        RequiredHardwareResponseDTO responseDTO = requiredHardwareService.findRequiredHardwareById(requiredHardwareId);
        return ResponseEntity.ok(responseDTO);
    }

    @PostMapping
    public ResponseEntity<RequiredHardwareResponseDTO> createRequiredHardware(@RequestBody RequiredHardwareRequestDTO requiredHardwareRequestDTO) {
        RequiredHardwareResponseDTO created = requiredHardwareService.createRequiredHardware(requiredHardwareRequestDTO);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @PutMapping("/{requiredHardwareId}")
    public ResponseEntity<RequiredHardwareResponseDTO> updateRequiredHardware(
            @PathVariable Long requiredHardwareId,
            @RequestBody RequiredHardwareRequestDTO requiredHardwareRequestDTO
    ) {
        RequiredHardwareResponseDTO responseDTO = requiredHardwareService.updateRequiredHardware(requiredHardwareId, requiredHardwareRequestDTO);
        return ResponseEntity.ok(responseDTO);
    }

    @DeleteMapping("/{requiredHardwareId}")
    public ResponseEntity<Void> deleteRequiredHardware(@PathVariable Long requiredHardwareId) {
        requiredHardwareService.deleteRequiredHardware(requiredHardwareId);
        return ResponseEntity.noContent().build();
    }
}
