package br.com.raroacademy.rarohardwares.exceptions.user;

public class UserPasswordException extends IllegalArgumentException {
    public UserPasswordException(String message) {
        super(message);
    }
}
