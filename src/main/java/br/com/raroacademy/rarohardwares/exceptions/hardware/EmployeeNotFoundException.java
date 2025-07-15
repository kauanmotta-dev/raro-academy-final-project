package br.com.raroacademy.rarohardwares.exceptions.hardware;

public class EmployeeNotFoundException extends RuntimeException {
    public EmployeeNotFoundException(String message) {
        super(message);
    }
}
