package br.com.raroacademy.rarohardwares.controller.hardware;

import br.com.raroacademy.rarohardwares.domain.employee.dto.EmployeeResponseDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.dto.HardwareTypesRequestDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.dto.HardwareTypesResponseDTO;
import br.com.raroacademy.rarohardwares.service.hardware.HardwareTypesService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@Slf4j
@RestController
@RequestMapping("/hardware-types")
@RequiredArgsConstructor
@Tag(name="Hardware Types", description = "Operations for creating, updating, retrieving, and deleting hardware type records.")
public class HardwareTypesController {

    private final HardwareTypesService hardwareTypesService;

    @Operation(
    summary = "Create new Hardware Type",
    description = "Creates a new hardware type using the provided request data",
    security = @SecurityRequirement(name = "bearerAuth")
            )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Hardware Type successfully created",
                    content = @Content(schema = @Schema(implementation = HardwareTypesResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Validation error", content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    @PostMapping
    public ResponseEntity<HardwareTypesResponseDTO> createNewHardwareType (@RequestBody @Valid HardwareTypesRequestDTO dto) {
        log.info("POST /hardware-types - Creating new hardware type with data: {}", dto);
        HardwareTypesResponseDTO response = hardwareTypesService.createHardwareType(dto);
        log.info("Hardware type created successfully with ID: {}", response.id());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @Operation(
            summary = "Overwrites an existing Hardware Type",
            description = "Overwrites an existing hardware type using the provided request data",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Hardware Type successfully updated",
                    content = @Content(schema = @Schema(implementation = HardwareTypesResponseDTO.class))),
            @ApiResponse(responseCode = "404", description = "Hardware Type not found error", content = @Content),
            @ApiResponse(responseCode = "400", description = "Validation error", content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    @PutMapping("/{ID_type}")
    public ResponseEntity<HardwareTypesResponseDTO> updateHardwareType (@PathVariable Long ID_type,@RequestBody @Valid HardwareTypesRequestDTO dto) {
        log.info("PUT /hardware-types/{} - Updating hardware type with data: {}", ID_type, dto);
        HardwareTypesResponseDTO response = hardwareTypesService.updateHardwareTypeById(ID_type, dto);
        log.info("Hardware type with ID {} updated successfully.", ID_type);
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Delete an existing Hardware Type",
            description = "Deletes an existing hardware type using the provided request data",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Hardware Type successfully deleted", content = @Content),
            @ApiResponse(responseCode = "404", description = "Hardware Type not found error", content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    @DeleteMapping("/{ID_type}")
    public ResponseEntity<Void> deleteHardwareType(@PathVariable Long ID_type) {
        log.info("DELETE /hardware-types/{} - Deleting hardware type", ID_type);
        hardwareTypesService.deleteHardwareType(ID_type);
        log.info("Hardware type with ID {} deleted successfully.", ID_type);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Retrieve the hardware type",
            description = "Retrieves an existing hardware type using the provided request data",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200",
                    description = "Hardware Type successfully retrieved",
                    content = @Content(schema = @Schema(implementation = HardwareTypesResponseDTO.class))
            ),
            @ApiResponse(responseCode = "404", description = "Hardware Type not found error", content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    @GetMapping("/{ID_type}")
    public ResponseEntity<HardwareTypesResponseDTO> getHardwareType(@PathVariable Long ID_type) {
        log.info("GET /hardware-types/{} - Retrieving hardware type", ID_type);
        HardwareTypesResponseDTO hardwareType = hardwareTypesService.findHardwareTypeById(ID_type);
        log.info("Hardware type with ID {} retrieved successfully.", ID_type);
        return ResponseEntity.ok(hardwareType);
    }
}
