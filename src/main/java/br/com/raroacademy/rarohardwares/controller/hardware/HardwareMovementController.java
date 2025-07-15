package br.com.raroacademy.rarohardwares.controller.hardware;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaremovement.dto.HardwareMovementRequestDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaremovement.dto.HardwareMovementResponseDTO;
import br.com.raroacademy.rarohardwares.service.hardware.HardwareMovementService;
import jakarta.validation.Valid;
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
    public ResponseEntity<HardwareMovementResponseDTO> registerHardwareMovement(@RequestBody @Valid HardwareMovementRequestDTO hardwareMovementRequestDTO) {
        HardwareMovementResponseDTO newHardwareMovement = hardwareMovementService.makeHardwareMovement(hardwareMovementRequestDTO);
        return new ResponseEntity<>(newHardwareMovement, HttpStatus.CREATED);
    }

    // Deve encontrar um empréstimo por ID do empréstimo.
    @GetMapping("/{HardwareMovementId}")
    public ResponseEntity<HardwareMovementResponseDTO> getHardwareMovementById(@PathVariable Long hardwareMovementId) {
        HardwareMovementResponseDTO hardwareMovement = hardwareMovementService.findByHardwareMovementId(hardwareMovementId);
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
    public ResponseEntity<HardwareMovementResponseDTO> updateHardwareMovement(@PathVariable Long hardwareMovementId, @RequestBody @Valid HardwareMovementRequestDTO updateRequest) {
        HardwareMovementResponseDTO updatedHardwareMovement = hardwareMovementService.updateHardwareMovement(hardwareMovementId, updateRequest);
        return ResponseEntity.ok(updatedHardwareMovement);
    }
}
