package br.com.raroacademy.rarohardwares.exceptions.hardware;

import br.com.raroacademy.rarohardwares.exceptions.global.NotFoundException;

public class RequiredHardwareNotFoundException extends NotFoundException {
  public RequiredHardwareNotFoundException(String message) {
    super(message);
  }
}
