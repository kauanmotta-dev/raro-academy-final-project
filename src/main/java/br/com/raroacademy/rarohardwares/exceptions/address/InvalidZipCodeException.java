package br.com.raroacademy.rarohardwares.exceptions.address;

public class InvalidZipCodeException extends RuntimeException {
    public InvalidZipCodeException(String message) {
        super(message);
    }
}
