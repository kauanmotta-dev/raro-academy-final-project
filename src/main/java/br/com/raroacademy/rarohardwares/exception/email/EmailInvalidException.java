package br.com.raroacademy.rarohardwares.exception.email;

public class EmailInvalidException extends IllegalArgumentException {
    public EmailInvalidException(String message) {
        super(message);
    }
}
