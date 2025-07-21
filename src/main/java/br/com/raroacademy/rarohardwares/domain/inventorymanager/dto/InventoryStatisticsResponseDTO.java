package br.com.raroacademy.rarohardwares.domain.inventorymanager.dto;

import java.util.Map;

    public record InventoryStatisticsResponseDTO (
            String hardwareTypeName,
            Double averageRestockTimeInDays,
            Double averageStockConsumptionTimeInDays,
            Map<String, Integer> averageShippingTimeByRegionInDays,
            Double defectiveRatePercentage
            ){
}
