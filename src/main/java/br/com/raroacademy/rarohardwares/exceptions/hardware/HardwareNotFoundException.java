package br.com.raroacademy.rarohardwares.exceptions.hardware;

import br.com.raroacademy.rarohardwares.exceptions.global.NotFoundException;

public class HardwareNotFoundException extends NotFoundException {
  public HardwareNotFoundException(String message) {
    super(message);
  }
}
