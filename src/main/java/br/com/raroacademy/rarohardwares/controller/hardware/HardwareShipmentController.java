package br.com.raroacademy.rarohardwares.controller.hardware;

import br.com.raroacademy.rarohardwares.domain.hardware.hardwareshipment.dto.HardwareShipmentResponseDTO;
import br.com.raroacademy.rarohardwares.service.hardware.HardwareShipmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/hardware-shipment/{hardwareMovementId}")
@RequiredArgsConstructor
@Tag(name = "Hardware Shipment", description = "Manage equipment shipment receiving and returning")
public class HardwareShipmentController {

    private final HardwareShipmentService hardwareShipmentService;

    @PostMapping("/employeeReceive")
    @Operation(summary = "Mark a hardware shipment as received by Employee",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Hardware movement has been marked as received"),
            @ApiResponse(responseCode = "404", description = "Hardware Movement not found")
    })
    public ResponseEntity<Void> markAsEmployeeReceived(@PathVariable Long hardwareMovementId) {
        log.info("Starting employeeReceive for movement ID: {}", hardwareMovementId);
        hardwareShipmentService.markAsHardwareShipmentEmployeeReceived(hardwareMovementId);
        log.info("Finished employeeReceive for movement ID: {}", hardwareMovementId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/return")
    @Operation(summary = "Mark a hardware shipment as returned",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Hardware movement has been marked as returned"),
            @ApiResponse(responseCode = "404", description = "Hardware Movement not found")
    })
    public ResponseEntity<Void> markAsReturned(@PathVariable Long hardwareMovementId) {
        log.info("Starting return to institution for movement ID: {}", hardwareMovementId);
        hardwareShipmentService.markAsHardwareShipmentReturned(hardwareMovementId);
        log.info("Finished return to institution for movement ID: {}", hardwareMovementId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/institutionReceive")
    @Operation(summary = "Mark a hardware shipment as received by Institution",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Hardware movement has been marked as received"),
            @ApiResponse(responseCode = "404", description = "Hardware Movement not found")
    })
    public ResponseEntity<Void> markAsInstitutionReceived(@PathVariable Long hardwareMovementId) {
        log.info("Starting Institution Receive for movement ID: {}", hardwareMovementId);
        hardwareShipmentService.markAsHardwareShipmentInstitutionReceived(hardwareMovementId);
        log.info("Finished Institution Receive for movement ID: {}", hardwareMovementId);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    @Operation(summary = "Get all hardware shipments by hardware movement ID",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "List of hardware movements returned successfully"),
            @ApiResponse(responseCode = "404", description =  "Hardware Movement not found!")
    })
    public ResponseEntity<List<HardwareShipmentResponseDTO>> getHardwareShipmentByHardwareMovementId(@PathVariable Long hardwareMovementId) {
        log.info("Starting get Hardware Shipment by Hardware Movement Id for movement ID: {}", hardwareMovementId);
        List<HardwareShipmentResponseDTO> responseDTO = hardwareShipmentService.getHardwareShipmentByHardwareMovementId(hardwareMovementId);
        log.info("Finished get Hardware Shipment by Hardware Movement ID for movement ID: {}", hardwareMovementId);
        return ResponseEntity.ok(responseDTO);
    }
}