package br.com.raroacademy.rarohardwares.exceptions.global;

public class BadRequestException extends RuntimeException {
  public BadRequestException(String message) {
    super(message);
  }
}
