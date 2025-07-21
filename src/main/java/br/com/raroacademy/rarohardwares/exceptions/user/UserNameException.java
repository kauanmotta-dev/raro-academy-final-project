package br.com.raroacademy.rarohardwares.exceptions.user;

public class UserNameException extends IllegalArgumentException {
    public UserNameException(String message) {
        super(message);
    }
}
