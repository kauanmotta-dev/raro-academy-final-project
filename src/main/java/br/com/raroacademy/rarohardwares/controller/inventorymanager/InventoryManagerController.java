package br.com.raroacademy.rarohardwares.controller.inventorymanager;

import java.util.List;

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

@RestController
@RequestMapping("/inventory-manager")
public class InventoryManagerController {
    @Autowired
    private InventoryManagerService inventoryManagerService;

    @GetMapping("/monthly-stock")
    public ResponseEntity<List<InventoryManagerResponseDTO>> checkMonthlyStock() {
        var userEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        List<InventoryManagerResponseDTO> responseDTO = inventoryManagerService.checkMonthlyInventoryDemand(userEmail);
        return ResponseEntity.ok(responseDTO);
    }

    @GetMapping("/shipment/{Shipment_Id}")
    public ResponseEntity<PredictShippingTimeDTO> predictShippingTime(@PathVariable Long Shipment_Id) {
        PredictShippingTimeDTO responseDTO = inventoryManagerService.predictShippingTime(Shipment_Id);
        return ResponseEntity.ok(responseDTO);
    }

    @GetMapping("/statistics/{id_type}")
    public ResponseEntity<InventoryStatisticsResponseDTO> getStatisticsByTypeId(@PathVariable Long id_type) {
        InventoryStatisticsResponseDTO responseDTO = inventoryManagerService.getHardwareStatistics(id_type);
        return ResponseEntity.ok(responseDTO);
    }

}
