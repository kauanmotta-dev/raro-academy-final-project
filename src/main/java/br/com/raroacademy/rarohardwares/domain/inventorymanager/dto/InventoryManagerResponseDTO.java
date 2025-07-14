package br.com.raroacademy.rarohardwares.domain.inventorymanager.dto;

import br.com.raroacademy.rarohardwares.domain.address.dto.AddressRequestDTO;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

public record InventoryManagerResponseDTO(
        Long typeId,
        String name,
        Integer availableAmount,
        Integer amountToBuy
) {
}