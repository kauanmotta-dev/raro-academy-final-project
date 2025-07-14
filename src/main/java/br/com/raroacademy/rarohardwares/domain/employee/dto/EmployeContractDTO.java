package br.com.raroacademy.rarohardwares.domain.employee.dto;

import java.time.LocalDate;

public record EmployeContractDTO (
        LocalDate contractTermination
){
}
