package br.com.raroacademy.rarohardwares.exception.hardware;

public class EmployeeNotFoundException extends RuntimeException {
    public EmployeeNotFoundException(String message) {
        super(message);
    }
}
