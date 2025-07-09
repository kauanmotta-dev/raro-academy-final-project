package br.com.raroacademy.rarohardwares.controller.shipment;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/loans/{loanId}")
public class ShippingController {

    @Autowired
    private ShippingService shippingService;

    @PostMapping("/ship")
    public ResponseEntity<Void> markAsShipped(@PathVariable Long loanId) {
        shippingService.shipLoan(loanId); // definir nome do méto.do depois!
    }

    @PostMapping("/receive")
    public ResponseEntity<Void> markAsReceived(@PathVariable Long loanId) {
        shippingService.receiveLoan(loanId); // definir nome do méto.do depois!
        return ResponseEntity.ok().build();
    }

    @PostMapping("/return")
    public ResponseEntity<Void> markAsReturned(@PathVariable Long loanId, @RequestBody ReturnRequestDTO returnRequest) {
        shippingService.returnLoanItems(loanId, returnRequest.getLoanedHardwareRegistryIds()); // definir nome do méto.do depois!
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{loanId}")
    public ResponseEntity<LoanResponseDTO> getLoanById(@PathVariable Long loanId) {
        return shippingService.getLoanById(loanId)
                .map(loan -> new ResponseEntity<>(loan, HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }
}

