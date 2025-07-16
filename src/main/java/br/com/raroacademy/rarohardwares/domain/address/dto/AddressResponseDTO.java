package br.com.raroacademy.rarohardwares.domain.address.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

public record AddressResponseDTO(

        @Schema(description = "Postal code of the address", example = "01311-300")
                String zipCode,

        @Schema(description = "Street name", example = "Avenida Paulista")
        String street,

        @Schema(description = "Additional address information", example = "Apartment 101, Block B")
        String complement,

        @Schema(description = "Unit identifier", example = "SP001")
        String unit,

        @Schema(description = "Neighborhood or district", example = "Bela Vista")
        String district,

        @Schema(description = "City name", example = "São Paulo")
        String city,

        @Schema(description = "Federal unit (state abbreviation)", example = "SP")
        String uf,

        @Schema(description = "Full state name", example = "São Paulo")
        String state,

        @Schema(description = "Geographic region", example = "Centro-Oeste")
        String region

) {}
