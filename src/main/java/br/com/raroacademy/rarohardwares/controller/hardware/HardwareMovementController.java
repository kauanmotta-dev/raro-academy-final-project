package br.com.raroacademy.rarohardwares.controller.hardware;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaremovement.dto.HardwareMovementRequestDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaremovement.dto.HardwareMovementResponseDTO;
import br.com.raroacademy.rarohardwares.service.hardware.HardwareMovementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/hardware-movement")
@RequiredArgsConstructor
@Tag(name = "Hardware Movement", description = "API for managing hardware movements")

public class HardwareMovementController {

    private final HardwareMovementService hardwareMovementService;

    @PostMapping
    @Operation(summary = "Register a new hardware movement",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Hardware movement registered successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request data")
    })
    public ResponseEntity<HardwareMovementResponseDTO> registerHardwareMovement(@RequestBody @Valid HardwareMovementRequestDTO hardwareMovementRequestDTO) {
        log.info("Request to register new hardware movement: {}", hardwareMovementRequestDTO);
        HardwareMovementResponseDTO newHardwareMovement = hardwareMovementService.makeHardwareMovement(hardwareMovementRequestDTO);
        log.info("Hardware movement registered successfully: {}", newHardwareMovement);
        return new ResponseEntity<>(newHardwareMovement, HttpStatus.CREATED);
    }

    @GetMapping("/{hardwareMovementId}")
    @Operation(summary = "Get hardware movement by ID",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Hardware movement found"),
            @ApiResponse(responseCode = "404", description = "Hardware movement not found")
    })
    public ResponseEntity<HardwareMovementResponseDTO> getHardwareMovementById(@PathVariable Long hardwareMovementId) {
        log.info("Fetching hardware movement by ID: {}", hardwareMovementId);
        HardwareMovementResponseDTO hardwareMovement = hardwareMovementService.findByHardwareMovementId(hardwareMovementId);
        log.info("Hardware movement found: {}", hardwareMovement);
        return ResponseEntity.ok(hardwareMovement);
    }

    @GetMapping
    @Operation(summary = "Get all hardware movements",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "List of hardware movements returned successfully")
    })
    public ResponseEntity<List<HardwareMovementResponseDTO>> getAllEmployeeHardwareMovement(@RequestParam(required = false) String employeeCPF) {

        List<HardwareMovementResponseDTO> hardwareMovementList;
        if (employeeCPF != null) {
            log.info("Fetching hardware movements for employee CPF: {}", employeeCPF);
            hardwareMovementList = hardwareMovementService.findHardwareMovementByEmployeeCPF(employeeCPF);
        } else {
            log.info("Fetching all hardware movements");
            hardwareMovementList = hardwareMovementService.findAllHardwareMovement();
        }
        log.info("Found {} hardware movement(s)", hardwareMovementList.size());
        return ResponseEntity.ok(hardwareMovementList);
    }

    @PutMapping("/{hardwareMovementId}")
    @Operation(summary = "Update a hardware movement by ID",
            security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Hardware movement updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid update data"),
            @ApiResponse(responseCode = "404", description = "Hardware movement not found")
    })
    public ResponseEntity<HardwareMovementResponseDTO> updateHardwareMovement(@PathVariable Long hardwareMovementId, @RequestBody @Valid HardwareMovementRequestDTO updateRequest) {
        log.info("Request to update hardware movement with ID {}: {}", hardwareMovementId, updateRequest);
        HardwareMovementResponseDTO updatedHardwareMovement = hardwareMovementService.updateHardwareMovement(hardwareMovementId, updateRequest);
        log.info("Hardware movement updated successfully: {}", updatedHardwareMovement);
        return ResponseEntity.ok(updatedHardwareMovement);
    }
}