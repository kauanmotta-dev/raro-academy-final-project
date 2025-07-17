package br.com.raroacademy.rarohardwares.domain.address.dto;


import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;


public record AddressRequestDTO(

        @JsonProperty("cep")
        @Schema(description = "Postal code of the address", example = "01311-300")
        String zipCode,

        @JsonProperty("unidade")
        @Schema(description = "Unit identifier", example = "SP001")
        String unit,

        @JsonProperty("complemento")
        @Schema(description = "Additional address information", example = "Apartment 101, Block B")
        String complement
) {}
