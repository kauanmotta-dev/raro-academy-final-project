package br.com.raroacademy.rarohardwares.exceptions.email;

public class EmailInvalidException extends IllegalArgumentException {
    public EmailInvalidException(String message) {
        super(message);
    }
}
