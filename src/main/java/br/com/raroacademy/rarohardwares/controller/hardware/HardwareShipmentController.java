package br.com.raroacademy.rarohardwares.controller.hardware;

import br.com.raroacademy.rarohardwares.domain.hardware.hardwareshipment.dto.HardwareShipmentResponseDTO;
import br.com.raroacademy.rarohardwares.service.hardware.HardwareShipmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/hardware-movement/{hardware-movement-id}")
public class HardwareShipmentController {

    @Autowired
    private HardwareShipmentService hardwareShipmentService;

    // A intenção desse Post aqui é registrar que os equipamentos saíram de BH!
    @PostMapping("/ship")
    public ResponseEntity<Void> markAsShipped(@PathVariable Long hardwareMovementId) {
        hardwareShipmentService.markAsShipped(hardwareMovementId); // definir nome do méto.do depois!
        return ResponseEntity.ok().build();
    }

    // Esse Post serve pro usuário registrar que os equipamentos chegaram até o endereço do colaborador.
    @PostMapping("/receive")
    public ResponseEntity<Void> markAsReceived(@PathVariable Long hardwareMovementId) {
        hardwareShipmentService.markAsReceived(hardwareMovementId); // definir nome do méto.do depois!
        return ResponseEntity.ok().build();
    }

    // Se o colaborador tiver que efetuar a devolução de um equipamento, é por esse Post que isso será registrado.
//-----------------------------------------------------------------------------------------------------------------------------------------------------------------
//    //PORQUE DOS PARAMETROS ADICIONAIS?
//    @PostMapping("/return")
//    public ResponseEntity<Void> markAsReturned(@PathVariable Long hardwareMovementId, @RequestBody ReturnRequestDTO returnRequest) {
//        hardwareShipmentService.markAsReturned(hardwareMovementId, returnRequest.getLoanedHardwareRegistryIds()); // definir nome do méto.do depois!
//        return ResponseEntity.ok().build();
//    }
    @PostMapping("/return")
    public ResponseEntity<Void> markAsReturned(@PathVariable Long hardwareMovementId) {
        hardwareShipmentService.markAsReturned(hardwareMovementId);
        return ResponseEntity.ok().build();
    }
//-------------------------------------------------------------------------------------------------------------------------------------------------------------------------

    //TIRAR DUVIDAS SOBRE O METADO
//    @GetMapping("/{hardwareMovementId}")
//    public ResponseEntity<HardwareMovementResponseDTO> getLoanById(@PathVariable Long hardwareMovementId) {
//        return HardwareShipmentController.this.hardwareShipmentService.getLoanById(hardwareMovementId)
//                .map(loan -> new ResponseEntity<>(loan, HttpStatus.OK))
//                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
//    }
    //PRECISA DE UM HANDLER
    @GetMapping("/{hardwareMovementId}")
    public ResponseEntity<HardwareShipmentResponseDTO> getHardwareShipmentByHardwareMovementId(@PathVariable Long hardwareMovementId) {
        HardwareShipmentResponseDTO responseDTO = hardwareShipmentService.getHardwareMovementById(hardwareMovementId);
                return ResponseEntity.ok(responseDTO);
    }
//-------------------------------------------------------------------------------------
}