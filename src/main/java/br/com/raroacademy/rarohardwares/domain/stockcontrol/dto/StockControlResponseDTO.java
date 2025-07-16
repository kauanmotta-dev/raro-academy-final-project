package br.com.raroacademy.rarohardwares.domain.stockcontrol.dto;

import java.time.LocalDate;
import java.util.List;

public record StockControlResponseDTO (
        Long id,
        List<String> hardwareSerialNumber,
        Integer quantity,
        Integer minimumQuantity,
        LocalDate HardwareReceivedDate,
        LocalDate HardwareExitDate
){
}
