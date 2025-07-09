package br.com.raroacademy.rarohardwares.domain.address.dto;


import com.fasterxml.jackson.annotation.JsonProperty;

public record AddressRequestDTO(
        @JsonProperty("cep")
        String zipCode,
        @JsonProperty("unidade")
        String unit,
        @JsonProperty("complemento")
        String complement
) {}
