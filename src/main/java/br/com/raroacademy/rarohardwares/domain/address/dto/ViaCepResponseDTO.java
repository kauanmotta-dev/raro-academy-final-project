package br.com.raroacademy.rarohardwares.domain.address.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ViaCepResponseDTO(

        @JsonProperty("cep")
        String zipCode,

        @JsonProperty("logradouro")
        String street,

        @JsonProperty("complemento")
        String complement,

        @JsonProperty("unidade")
        String unit,

        @JsonProperty("bairro")
        String district,

        @JsonProperty("localidade")
        String city,

        @JsonProperty("uf")
        String uf,

        @JsonProperty("estado")
        String state,

        @JsonProperty("regiao")
        String region

) {}
