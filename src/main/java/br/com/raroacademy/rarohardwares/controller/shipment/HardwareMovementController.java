package br.com.raroacademy.rarohardwares.controller.shipment;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaremovement.dto.HardwareMovementRequestDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaremovement.dto.HardwareMovementResponseDTO;
import br.com.raroacademy.rarohardwares.service.hardware.hardwaremovement.HardwareMovementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/hardware-movement")
public class HardwareMovementController {

    @Autowired
    private HardwareMovementService hardwareMovementService;


    // Esse méto.do deve criar um novo empréstimo, registrando especificamente quais equipamentos foram solicitados.
    @PostMapping
    public ResponseEntity<HardwareMovementResponseDTO> registerHardwareMovement(@RequestBody HardwareMovementRequestDTO hardwareMovementRequestDTO) {
        HardwareMovementResponseDTO newHardwareMovement = hardwareMovementService.registerHardwareMoviment(hardwareMovementRequestDTO);
        return new ResponseEntity<>(newHardwareMovement, HttpStatus.CREATED);
    }

    // Deve encontrar um empréstimo por ID do empréstimo.
    @GetMapping("/{HardwareMovementId}")
    public ResponseEntity<HardwareMovementResponseDTO> getHardwareMovementById(@PathVariable Long HardwareMovementId) {
        HardwareMovementResponseDTO hardwareMovement = hardwareMovementService.findByHardwareMovementId(HardwareMovementId);
        return ResponseEntity.ok(hardwareMovement);
    }


    // O endpoint pra um Get que busque todos os empréstimos associados a um colaborador identificado por ID. Pra isso acontecer, tem que criar a lógica disso no repositório!
    @GetMapping
    public ResponseEntity<List<HardwareMovementResponseDTO>> getAllEmployeeHardwareMovement(@RequestParam(required = false) String employeeCPF) {

        List<HardwareMovementResponseDTO> hardwareMovementList;
        if (employeeCPF != null) {
            hardwareMovementList = hardwareMovementService.findHardwareMovementByEmployeeCPF(employeeCPF);
        } else {
            hardwareMovementList = hardwareMovementService.findAllHardwareMovement();
        }
        return ResponseEntity.ok(hardwareMovementList);
    }

    @PutMapping("/{HardwareMovementId}")
    public ResponseEntity<HardwareMovementResponseDTO> updateHardwareMovement(@PathVariable Long HardwareMovementId, @RequestBody HardwareMovementRequestDTO updateRequest) {
        HardwareMovementResponseDTO updatedHardwareMovement = hardwareMovementService.updateHardwareMovement(HardwareMovementId, updateRequest);
        return ResponseEntity.ok(updatedHardwareMovement);
    }

    //MELHORAR NO SERVICE
    // OBS.: Na prática o méto.do 'cancelLoan' não deve apagar do banco de dados o empréstimo; só mudar o status dos equipamentos atrelados a ele para refletir que estão livres.
    // OBS2.: O cancelLoan só deve ser chamado depois que o equipamento efetivamente retornou pra BH.
    @DeleteMapping("/{HardwareMovementId}")
    public ResponseEntity<Void> cancelHardwareMovement(@PathVariable Long HardwareMovementId) {
        hardwareMovementService.cancelHardwareMovement(HardwareMovementId);
        return ResponseEntity.noContent().build();
    }

}
