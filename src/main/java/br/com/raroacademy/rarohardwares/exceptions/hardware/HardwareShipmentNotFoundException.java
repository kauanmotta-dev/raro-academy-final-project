package br.com.raroacademy.rarohardwares.exceptions.hardware;

import br.com.raroacademy.rarohardwares.exceptions.global.NotFoundException;

public class HardwareShipmentNotFoundException extends NotFoundException {
  public HardwareShipmentNotFoundException(String message) {
    super(message);
  }
}
