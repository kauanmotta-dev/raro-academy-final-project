package br.com.raroacademy.rarohardwares.exceptions.address;

import br.com.raroacademy.rarohardwares.exceptions.BadRequestException;

public class InvalidRegionException extends BadRequestException {
    public InvalidRegionException(String message) {
        super(message);
    }
}
