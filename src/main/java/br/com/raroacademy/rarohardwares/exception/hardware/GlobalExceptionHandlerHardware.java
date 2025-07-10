package br.com.raroacademy.rarohardwares.exception.hardware;

import br.com.raroacademy.rarohardwares.domain.hardware.hardwareshipment.identity.HardwareShipment;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandlerHardware {

    @ExceptionHandler(EmployeeNotFoundException.class)
    public ResponseEntity<String> handleEmployeeNotFound(EmployeeNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }

    @ExceptionHandler(HardwareNotFoundException.class)
    public ResponseEntity<String> handleHardwareNotFound(HardwareNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }

    @ExceptionHandler(HardwareMovementNotFoundException.class)
    public ResponseEntity<String> handleMovementNotFound(HardwareMovementNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }

    @ExceptionHandler(HardwareShipmentNotFoundException.class)
    public ResponseEntity<String> handleShipmentNotFound(HardwareShipmentNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }

    @ExceptionHandler(HardwareValidationException.class)
    public ResponseEntity<String> handleValidationException(HardwareValidationException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }
}
