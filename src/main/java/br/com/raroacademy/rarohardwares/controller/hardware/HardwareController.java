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
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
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
        log.info("POST /api/hardwares - Registering hardware: {}", dto);
        HardwareResponseDTO responseDTO = hardwareService.registerHardware(dto);
        log.info("Hardware registered successfully: {}", responseDTO.serialNumber());
        return ResponseEntity.ok(responseDTO);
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
        log.info("PATCH /api/hardwares/status - Updating status to '{}' for serials: {}", status, serials);
        List<HardwareResponseDTO> hardwareUpdated = hardwareService.updateHardware(serials, status);
        log.info("Updated {} hardware(s)", hardwareUpdated.size());
        return ResponseEntity.ok(hardwareUpdated);
    }

    @DeleteMapping
    @Operation(summary = "Delete hardwares by serial numbers",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Hardwares deleted successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid serial numbers list")
    })
    public ResponseEntity<Void> delete(@RequestBody @NotEmpty List<String> serials) {
        log.info("DELETE /api/hardwares - Deleting hardware(s) with serials: {}", serials);
        hardwareService.deleteHardware(serials);
        log.info("Hardware(s) deleted successfully");
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @Operation(summary = "Get all hardwares",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "List of hardwares returned successfully")
    })
    public ResponseEntity<List<HardwareResponseDTO>> findAll() {
        log.info("GET /api/hardwares - Fetching all hardwares");
        List<HardwareResponseDTO> hardwaresDTO = hardwareService.findAllHardwares();
        log.info("Fetched {} hardware(s)", hardwaresDTO.size());
        return ResponseEntity.ok(hardwaresDTO);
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
        log.info("GET /api/hardwares/by-serials - Fetching hardware(s) by serials: {}", serials);
        List<HardwareResponseDTO> hardwaresDTO = hardwareService.findBySerialNumber(serials);
        log.info("Found {} hardware(s)", hardwaresDTO.size());
        return ResponseEntity.ok(hardwaresDTO);
    }
}