package br.com.raroacademy.rarohardwares.controller.shipment;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/loans")
public class LoanController {

    @Autowired
    private LoanService loanService;


    // Esse méto.do deve criar um novo empréstimo, registrando especificamente quais equipamentos foram solicitados.
    @PostMapping
    public ResponseEntity<LoanSummaryDTO> createLoan(@RequestBody LoanRequestDTO loanRequest) {
        LoanSummaryDTO newLoan = loanService.registerLoan(loanRequest);
        return new ResponseEntity<>(newLoan, HttpStatus.CREATED);
    }

    // Deve encontrar um empréstimo por ID do empréstimo.
    @GetMapping("/{loanId}")
    public ResponseEntity<LoanSummaryDTO> getLoanById(@PathVariable Long loanId) {
        LoanSummaryDTO loan = loanService.findLoanSummaryById(loanId);
        return ResponseEntity.ok(loan);
    }


    // O endpoint pra um Get que busque todos os empréstimos associados a um colaborador identificado por ID. Pra isso acontecer, tem que criar a lógica disso no repositório!
    @GetMapping
    public ResponseEntity<List<LoanSummaryDTO>> getAllEmployeeLoans(@RequestParam(required = false) Long employeeId) {

        List<LoanSummaryDTO> loans;
        if (employeeId != null) {
            loans = loanService.findLoansByEmployeeId(employeeId);
        } else {
            loans = loanService.findAllLoans();
        }
        return ResponseEntity.ok(loans);
    }

    @PutMapping("/{loanId}")
    public ResponseEntity<LoanSummaryDTO> updateLoan(@PathVariable Long loanId, @RequestBody LoanRequestDTO updateRequest) {
        LoanSummaryDTO updatedLoan = loanService.updateLoan(loanId, updateRequest);
        return ResponseEntity.ok(updatedLoan);
    }

    // OBS.: Na prática o méto.do 'cancelLoan' não deve apagar do banco de dados o empréstimo; só mudar o status dos equipamentos atrelados a ele para refletir que estão livres.
    // OBS2.: O cancelLoan só deve ser chamado depois que o equipamento efetivamente retornou pra BH.
    @DeleteMapping("/{loanId}")
    public ResponseEntity<Void> cancelLoan(@PathVariable Long loanId) {
        loanService.cancelLoan(loanId);
        return ResponseEntity.noContent().build();
    }

}
