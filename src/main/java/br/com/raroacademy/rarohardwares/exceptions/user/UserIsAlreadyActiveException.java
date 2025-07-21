package br.com.raroacademy.rarohardwares.exceptions.user;

public class UserIsAlreadyActiveException extends RuntimeException {
    public UserIsAlreadyActiveException(String message) {
        super(message);
    }
}
