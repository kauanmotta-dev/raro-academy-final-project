package br.com.raroacademy.rarohardwares.exception.employee;


public class EmployeeNotFoundException extends RuntimeException {
    public EmployeeNotFoundException(String message) {
        super(message);
    }

}
