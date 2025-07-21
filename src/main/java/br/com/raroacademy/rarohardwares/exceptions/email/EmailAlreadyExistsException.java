package br.com.raroacademy.rarohardwares.exceptions.email;

public class EmailAlreadyExistsException extends RuntimeException {
    public EmailAlreadyExistsException(String message) {
        super(message);
    }
}
