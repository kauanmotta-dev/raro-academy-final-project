package br.com.raroacademy.rarohardwares.exceptions.user;

public class UserIsNotActiveException extends RuntimeException {
    public UserIsNotActiveException(String message) {
        super(message);
    }
}
