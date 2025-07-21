package br.com.raroacademy.rarohardwares.exceptions.employee;

import br.com.raroacademy.rarohardwares.exceptions.global.NotFoundException;

public class EmployeeNotFoundException extends NotFoundException {
    public EmployeeNotFoundException(String message) {
        super(message);
    }

}
