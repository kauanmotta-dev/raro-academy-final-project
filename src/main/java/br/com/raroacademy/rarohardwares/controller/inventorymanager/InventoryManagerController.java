package br.com.raroacademy.rarohardwares.controller.inventorymanager;

import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.raroacademy.rarohardwares.domain.inventorymanager.dto.InventoryManagerResponseDTO;
import br.com.raroacademy.rarohardwares.domain.inventorymanager.dto.InventoryStatisticsResponseDTO;
import br.com.raroacademy.rarohardwares.domain.inventorymanager.dto.PredictShippingTimeDTO;
import br.com.raroacademy.rarohardwares.service.inventorymanager.InventoryManagerService;

@Slf4j
@RestController
@RequestMapping("/inventory-manager")
public class InventoryManagerController {
    @Autowired
    private InventoryManagerService inventoryManagerService;

    @Operation(
            summary = "Check the availability of hardwares currently in stock against demand from employees",
            description = "Checks if the available units of a given type of hardware currently in stock meets employees' demand without compromising their minimum available units",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Monthly Stock was checked with success",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = InventoryManagerResponseDTO.class)))
            ),
            @ApiResponse(responseCode = "400", description = "There was no valid user email to inform the need to buy", content = @Content),
            @ApiResponse(responseCode = "404", description = "Hardware Type not found error", content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    @GetMapping("/stock")
    public ResponseEntity<List<InventoryManagerResponseDTO>> checkStock() {
        log.info("GET /inventory-manager/stock - Checking hardware stock availability");
        var userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        List<InventoryManagerResponseDTO> responseDTO = inventoryManagerService.checkInventoryDemand();
        log.info("Stock check completed, found {} hardware entries", responseDTO.size());
        return ResponseEntity.ok(responseDTO);
    }

    @Operation(
            summary = "Predict how many days are left until a hardware reaches its intended destination",
            description = "Predicts how many days a shipment will take to reach its destination. Works for either inbound or outbound shipments and takes into account relevant factors that might contribute to shorter or longer delays, such as distance and ongoing security certification process",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Shipping Time was predicted with success",
                    content = @Content(schema = @Schema(implementation = PredictShippingTimeDTO.class))
            ),
            @ApiResponse(responseCode = "404", description = "Hardware Shipment not found error", content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid Region exception", content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    @GetMapping("/shipment/{Shipment_Id}")
    public ResponseEntity<PredictShippingTimeDTO> predictShippingTime(@PathVariable Long Shipment_Id) {
        log.info("GET /inventory-manager/shipment/{} - Predicting shipping time", Shipment_Id);
        PredictShippingTimeDTO responseDTO = inventoryManagerService.predictShippingTime(Shipment_Id);
        log.info("Shipping time prediction completed for shipment ID {}", Shipment_Id);
        return ResponseEntity.ok(responseDTO);
    }

    @Operation(
            summary = "Get statistics pertaining to one type of hardware",
            description = "Pulls statistics for one type of hardware, namely: 1) Average restock time: how long it takes in average for purchased hardware units of the given hardware type to reach Raro's offices so they become available to employees. Takes into account the data from the previous 6 months; 2) Average consumption time: how long it would take for the average demand over that hardware type to consume its remaining stock; 3) Average shipping time: how long units of a particular type of hardware take to reach their intended destinations; 4) Defective rate: the ratio of damaged, no longer working units of a given hardware type to their functional counterparts",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Statistics by hardware type id was calculated with success",
                    content = @Content(schema = @Schema(implementation = InventoryStatisticsResponseDTO.class))
            ),
            @ApiResponse(responseCode = "404", description = "Hardware Type not found error", content = @Content),
            @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    @GetMapping("/statistics/{id_type}")
    public ResponseEntity<InventoryStatisticsResponseDTO> getStatisticsByTypeId(@PathVariable Long id_type) {
        log.info("GET /inventory-manager/statistics/{} - Fetching statistics for hardware type", id_type);
        InventoryStatisticsResponseDTO responseDTO = inventoryManagerService.getHardwareStatistics(id_type);
        log.info("Statistics fetched successfully for hardware type {}", id_type);
        return ResponseEntity.ok(responseDTO);
    }

}
