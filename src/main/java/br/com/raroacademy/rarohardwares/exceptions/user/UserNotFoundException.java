package br.com.raroacademy.rarohardwares.exceptions.user;

import br.com.raroacademy.rarohardwares.exceptions.global.NotFoundException;

public class UserNotFoundException extends NotFoundException {
    public UserNotFoundException(String message) {
        super(message);
    }
}
