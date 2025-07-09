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

    // A intenção desse Post aqui é registrar que os equipamentos saíram de BH!
    @PostMapping("/ship")
    public ResponseEntity<Void> markAsShipped(@PathVariable Long loanId) {
        shippingService.shipLoan(loanId); // definir nome do méto.do depois!
        return ResponseEntity.ok().build();
    }

    // Esse Post serve pro usuário registrar que os equipamentos chegaram até o endereço do colaborador.
    @PostMapping("/receive")
    public ResponseEntity<Void> markAsReceived(@PathVariable Long loanId) {
        shippingService.receiveLoan(loanId); // definir nome do méto.do depois!
        return ResponseEntity.ok().build();
    }

    // Se o colaborador tiver que efetuar a devolução de um equipamento, é por esse Post que isso será registrado.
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

