package br.com.raroacademy.rarohardwares.domain.stockcontrol.dto;

import java.util.List;

public record StockControlRequestDTO (
        List<String> hardwareSerialNumber,
        Integer quantity,
        Integer minimumQuantity
){
}
