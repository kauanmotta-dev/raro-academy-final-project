package br.com.raroacademy.rarohardwares.controller.hardware;

import br.com.raroacademy.rarohardwares.domain.hardware.hardware.dto.HardwareRequestDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardware.dto.HardwareResponseDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.HardwareStatus;
import br.com.raroacademy.rarohardwares.service.hardware.HardwareService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/hardwares")
@RequiredArgsConstructor
@Tag(name = "Hardware" , description = "API for hardware management")
public class HardwareController {

    private final HardwareService hardwareService;

    @PostMapping
    @Operation(summary = "Register a new hardware",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Status updated successfully!"),
            @ApiResponse(responseCode = "400", description = "Invalids data!")
    })
    public ResponseEntity<HardwareResponseDTO> register(@RequestBody @Valid HardwareRequestDTO dto) {
        HardwareResponseDTO response = hardwareService.registerHardware(dto);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/status")
    @Operation(summary = "Update the status of hardwares",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Status updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid parameters")
    })
    public ResponseEntity<List<HardwareResponseDTO>> updateStatus(
            @RequestParam @NotEmpty List<String> serials,
            @RequestParam HardwareStatus status
    ) {
        List<HardwareResponseDTO> updated = hardwareService.updateHardware(serials, status);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping
    @Operation(summary = "Delete hardwares by serial numbers",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Hardwares deleted successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid serial numbers list")
    })
    public ResponseEntity<Void> delete(@RequestBody @NotEmpty List<String> serials) {
        hardwareService.deleteHardware(serials);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @Operation(summary = "Get all hardwares",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "List of hardwares returned successfully")
    })
    public ResponseEntity<List<HardwareResponseDTO>> findAll() {
        return ResponseEntity.ok(hardwareService.findAllHardwares());
    }

    @GetMapping("/by-serials")
    @Operation(summary = "Find hardwares by serial numbers",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Found hardwares returned successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid serial numbers list")
    })
    public ResponseEntity<List<HardwareResponseDTO>> findBySerials(
            @RequestParam @NotEmpty List<String> serials
    ) {
        return ResponseEntity.ok(hardwareService.findBySerialNumber(serials));
    }
}