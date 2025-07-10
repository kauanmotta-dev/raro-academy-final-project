package br.com.raroacademy.rarohardwares.domain.hardware.hardwareshipment.dto;

import br.com.raroacademy.rarohardwares.domain.hardware.hardwaremovement.entity.HardwareMovement;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.List;

public record HardwareShipmentRequestDTO(

        @NotEmpty (message = "The Hardware Serial Number cannot be empty!")
        List<String> hardwareSerialNumber,

        @NotBlank(message = "The Employee CPF cannot be empty!")
        String employeeCFP,

        @NotNull(message = "The Hardware Movement cannot be empty!")
        Long hardwareMovement,

        @NotNull(message = "The shipping date is mandatory1")
        @PastOrPresent(message = "the shipping date cannot be in future!")
        LocalDate hardwareShipping,


        LocalDate hardwareReceivedDate,
        LocalDate hardwareReturnDate,

        @Size(max = 500, message = "The observation cannot exceed 500 characters!")
        String observation
){}
