package br.com.raroacademy.rarohardwares.exception.hardware;

public class HardwareNotFoundException extends RuntimeException {
  public HardwareNotFoundException(String message) {
    super(message);
  }
}
