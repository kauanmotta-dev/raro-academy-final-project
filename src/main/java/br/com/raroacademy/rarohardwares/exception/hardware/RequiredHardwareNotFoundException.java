package br.com.raroacademy.rarohardwares.exception.hardware;

public class RequiredHardwareNotFoundException extends RuntimeException {
  public RequiredHardwareNotFoundException(String message) {
    super(message);
  }
}
