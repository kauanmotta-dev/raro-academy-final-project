package br.com.raroacademy.rarohardwares.domain.inventorymanager.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;


    public record InventoryStatisticsResponseDTO (
            String hardwareTypeName,
            Double averageRestockTimeInDays,
            Double averageStockConsumptionTimeInDays,
            Map<String, Integer> averageShippingTimeByRegionInDays,
            Double defectiveRatePercentage
            ){
}
