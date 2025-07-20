package br.com.raroacademy.rarohardwares.controller.hardware;

import br.com.raroacademy.rarohardwares.domain.hardware.hardwareshipment.dto.HardwareShipmentResponseDTO;
import br.com.raroacademy.rarohardwares.service.hardware.HardwareShipmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
        hardwareShipmentService.markAsHardwareShipmentEmployeeReceived(hardwareMovementId);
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
        hardwareShipmentService.markAsHardwareShipmentReturned(hardwareMovementId);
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
        hardwareShipmentService.markAsHardwareShipmentInstitutionReceived(hardwareMovementId);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    @Operation(summary = "Get all hardware shipments by hardware movement ID",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Hardware movement registered successfully"),
            @ApiResponse(responseCode = "404", description =  "List of hardware movements returned successfully")
    })
    public ResponseEntity<List<HardwareShipmentResponseDTO>> getHardwareShipmentByHardwareMovementId(@PathVariable Long hardwareMovementId) {
        List<HardwareShipmentResponseDTO> responseDTO = hardwareShipmentService.getHardwareShipmentByHardwareMovementId(hardwareMovementId);
        return ResponseEntity.ok(responseDTO);
    }
}