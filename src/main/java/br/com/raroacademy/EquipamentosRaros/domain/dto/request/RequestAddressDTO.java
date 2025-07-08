package br.com.raroacademy.EquipamentosRaros.domain.dto.request;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RequestAddressDTO {

    @NotNull
    private int cep;
    @NotBlank
    private String logradouro;
    private String complemento;
    private String unidade;
    @NotBlank
    private String bairro;
    private String localidade;
    @NotBlank
    private String uf;
    @NotBlank
    private String estado;
    private String regiao;
    private int ibge;
    private int gia;
    private int ddd;
    private int siafi;
}
