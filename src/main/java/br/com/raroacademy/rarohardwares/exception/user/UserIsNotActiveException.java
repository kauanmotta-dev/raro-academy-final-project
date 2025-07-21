package br.com.raroacademy.rarohardwares.exception.user;

public class UserIsNotActiveException extends RuntimeException {
    public UserIsNotActiveException(String message) {
        super(message);
    }
}
