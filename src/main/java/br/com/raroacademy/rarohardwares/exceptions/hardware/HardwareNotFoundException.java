package br.com.raroacademy.rarohardwares.exceptions.hardware;

public class HardwareNotFoundException extends RuntimeException {
  public HardwareNotFoundException(String message) {
    super(message);
  }
}
