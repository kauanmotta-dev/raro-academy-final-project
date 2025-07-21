package br.com.raroacademy.rarohardwares.exception.user;

public class UserIsAlreadyActiveException extends RuntimeException {
    public UserIsAlreadyActiveException(String message) {
        super(message);
    }
}
