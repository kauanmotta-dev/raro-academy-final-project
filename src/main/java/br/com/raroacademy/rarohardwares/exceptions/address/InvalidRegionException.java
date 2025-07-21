package br.com.raroacademy.rarohardwares.exceptions.address;

import br.com.raroacademy.rarohardwares.exceptions.global.BadRequestException;

public class InvalidRegionException extends BadRequestException {
    public InvalidRegionException(String message) {
        super(message);
    }
}
