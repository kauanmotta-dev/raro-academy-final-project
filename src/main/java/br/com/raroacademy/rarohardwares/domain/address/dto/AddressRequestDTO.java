package br.com.raroacademy.rarohardwares.domain.address.dto;


public record AddressRequestDTO(
        String cep,
        String unidade,
        String complemento
) {}
