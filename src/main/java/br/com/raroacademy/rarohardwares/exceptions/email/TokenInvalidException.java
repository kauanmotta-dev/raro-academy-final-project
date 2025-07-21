package br.com.raroacademy.rarohardwares.exceptions.email;

public class TokenInvalidException extends IllegalArgumentException {
    public TokenInvalidException(String message) {
        super(message);
    }
}
