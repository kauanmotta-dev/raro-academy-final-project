package br.com.raroacademy.rarohardwares.exceptions.hardware;

import br.com.raroacademy.rarohardwares.exceptions.global.NotFoundException;

public class HardwareTypeNotFoundException extends NotFoundException {
  public HardwareTypeNotFoundException(String message) {
    super(message);
  }
}
