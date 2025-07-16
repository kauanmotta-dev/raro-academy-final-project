package br.com.raroacademy.rarohardwares.domain.inventorymanager.dto;

public record InventoryManagerResponseDTO(
        Long typeId,
        String name,
        Integer availableAmount,
        Integer amountToBuy
) {
}