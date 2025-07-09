package br.com.raroacademy.rarohardwares.controller.user;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/shipping")
public class ShippingController {

    @Autowired
    private ShippingService shippingService;

    @GetMapping("/{loanId}")
    public ResponseEntity<LoanResponseDTO> getLoanById(@PathVariable Long loanId) {
        return shippingService.getLoanById(loanId)
                .map(loan -> new ResponseEntity<>(loan, HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @PostMapping("/loans/{loanId}/ship")
    public ResponseEntity<LoanResponseDTO> shipLoan(@PathVariable Long loanId, @RequestBody ShipLoanRequestDTO requestDTO) {
        try {
            LoanResponseDTO shippedLoan = shippingService.shipLoan(loanId, requestDTO);
            return new ResponseEntity<>(shippedLoan, HttpStatus.OK);
        } catch (EntityNotFoundException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
///
///
@PostMapping("/loans/{loanId}/receive")
public ResponseEntity<LoanResponseDTO> confirmReceipt (@PathVariable Long loanId, @RequestBody ConfirmReceiptRequestDTO requestDTO) {
    try {
        LoanResponseDTO receivedLoan = shippingService.confirmReceipt(loanId, requestDTO);
        return new ResponseEntity<>(receivedLoan, HttpStatus.OK);
    } catch (EntityNotFoundException e) {
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    } catch (Exception e) {
        return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
    }
}

    @PatchMapping("/hardware/{registryId}/return")
    public ResponseEntity<LoanedHardwareSpecsDTO> registerHardwareReturn(
            @PathVariable Long registryId,
            @RequestBody RegisterHardwareReturnDTO requestDTO) {
        try {
            LoanedHardwareSpecsDTO returnedHardware = shippingService.registerHardwareReturn(registryId, requestDTO);
            return new ResponseEntity<>(returnedHardware, HttpStatus.OK);
        } catch (EntityNotFoundException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}

