package br.com.raroacademy.rarohardwares.exception.email;

public class TokenInvalidException extends IllegalArgumentException {
    public TokenInvalidException(String message) {
        super(message);
    }
}
