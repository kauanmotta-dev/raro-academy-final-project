package br.com.raroacademy.EquipamentosRaros.domain.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RequestUserDTO {

    @NotBlank
    private String name;

    @NotBlank
    @Email(message = "invalid email")
    private String email;

    @NotBlank
    @Size(min = 6, message = "The password must contain 6 characters")
    private String password;

}
