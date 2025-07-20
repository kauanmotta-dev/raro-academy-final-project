package br.com.raroacademy.rarohardwares.controller.hardware;
import br.com.raroacademy.rarohardwares.domain.hardware.requiredhardware.dto.RequiredHardwareRequestDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.requiredhardware.dto.RequiredHardwareResponseDTO;
import br.com.raroacademy.rarohardwares.service.hardware.RequiredHardwareService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/required-hardware")
@RequiredArgsConstructor
public class RequiredHardwareController {
    private final RequiredHardwareService requiredHardwareService;

    @Operation(
            summary = "Retrieve the request for a type of hardware using the request's ID",
            description = "Retrieves the request for a type of hardware using the provided request data",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Required Hardware successfully retrieved",
                    content = @Content(schema = @Schema(implementation = RequiredHardwareResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Required Hardware not found error",content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    @GetMapping("/{requiredHardwareId}")
    public ResponseEntity<RequiredHardwareResponseDTO> findRequiredHardwareById(@PathVariable Long requiredHardwareId) {
        log.info("GET /required-hardware/{} - Retrieving required hardware by ID", requiredHardwareId);
        RequiredHardwareResponseDTO responseDTO = requiredHardwareService.findRequiredHardwareById(requiredHardwareId);
        log.info("Required hardware with ID {} successfully retrieved", requiredHardwareId);
        return ResponseEntity.ok(responseDTO);
    }

    @Operation(
            summary = "Register a new request for a hardware type",
            description = "Registers the request for a hardware type using the provided request data",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Required Hardware successfully created",
                    content = @Content(schema = @Schema(implementation = RequiredHardwareResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Validation error", content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    @PostMapping
    public ResponseEntity<RequiredHardwareResponseDTO> createRequiredHardware(@RequestBody @Valid RequiredHardwareRequestDTO requiredHardwareRequestDTO) {
        log.info("POST /required-hardware - Creating required hardware with data: {}", requiredHardwareRequestDTO);
        RequiredHardwareResponseDTO created = requiredHardwareService.createRequiredHardware(requiredHardwareRequestDTO);
        log.info("Required hardware successfully created with ID: {}", created.idRequiredHardware());
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @Operation(
            summary = "Overwrite an existing request for a hardware type",
            description = "Overwrites an existing request for a hardware type using the provided request data",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Required Hardware successfully updated",
                    content = @Content(schema = @Schema(implementation = RequiredHardwareResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Required Hardware not found error", content = @Content),
            @ApiResponse(responseCode = "404", description = "Hardware Type not found error", content = @Content),
            @ApiResponse(responseCode = "404", description = "Employee not found error", content = @Content),
            @ApiResponse(responseCode = "400", description = "Validation error", content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    @PutMapping("/{requiredHardwareId}")
    public ResponseEntity<RequiredHardwareResponseDTO> updateRequiredHardware(
            @PathVariable Long requiredHardwareId,
            @RequestBody @Valid RequiredHardwareRequestDTO requiredHardwareRequestDTO
    ) {
        log.info("PUT /required-hardware/{} - Updating required hardware with data: {}", requiredHardwareId, requiredHardwareRequestDTO);
        RequiredHardwareResponseDTO responseDTO = requiredHardwareService.updateRequiredHardware(requiredHardwareId, requiredHardwareRequestDTO);
        log.info("Required hardware with ID {} successfully updated", requiredHardwareId);
        return ResponseEntity.ok(responseDTO);
    }

    @Operation(
            summary = "Delete an existing request for a hardware type",
            description = "Deletes an existing request for a hardware type using the provided request data",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Required Hardware successfully deleted", content = @Content),
            @ApiResponse(responseCode = "404", description = "Required Hardware not found error", content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    @DeleteMapping("/{requiredHardwareId}")
    public ResponseEntity<Void> deleteRequiredHardware(@PathVariable Long requiredHardwareId) {
        log.info("DELETE /required-hardware/{} - Deleting required hardware", requiredHardwareId);
        requiredHardwareService.deleteRequiredHardware(requiredHardwareId);
        log.info("Required hardware with ID {} successfully deleted", requiredHardwareId);
        return ResponseEntity.noContent().build();
    }
}
