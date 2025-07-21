package br.com.raroacademy.rarohardwares.exception.user;

public class UserPasswordException extends IllegalArgumentException {
    public UserPasswordException(String message) {
        super(message);
    }
}
