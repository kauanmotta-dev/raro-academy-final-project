package br.com.raroacademy.rarohardwares.exceptions;

import br.com.raroacademy.rarohardwares.exceptions.address.InvalidZipCodeException;
import br.com.raroacademy.rarohardwares.exceptions.employee.EmployeeAlreadyExistsException;
import br.com.raroacademy.rarohardwares.exceptions.employee.InvalidContractTerminationDateException;
import br.com.raroacademy.rarohardwares.exceptions.employee.EmployeeNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleGenericException(Exception e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("An unexpected error occurred. Please try again later.");
    }

    @ExceptionHandler(EmployeeNotFoundException.class)
    public ResponseEntity<String> handleEmployeeNotFound(EmployeeNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }

    @ExceptionHandler(EmployeeAlreadyExistsException.class)
    public ResponseEntity<String> handleEmployeAlreadyExists(EmployeeAlreadyExistsException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }

    @ExceptionHandler(InvalidContractTerminationDateException.class)
    public ResponseEntity<String> handleEmployeeContractTerminationDateBeforeStart(InvalidContractTerminationDateException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }

    @ExceptionHandler(InvalidZipCodeException.class)
    public ResponseEntity<String> handleInvalidZipCode(InvalidZipCodeException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }
}
