package br.com.raroacademy.rarohardwares.service.inventorymanager;

import br.com.raroacademy.rarohardwares.domain.employee.dto.EmployeeResponseDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaremovement.entity.HardwareMovement;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.entity.HardwareTypes;
import br.com.raroacademy.rarohardwares.service.hardware.HardwareService;
import br.com.raroacademy.rarohardwares.service.hardware.HardwareShipmentService;
import br.com.raroacademy.rarohardwares.service.hardware.HardwareTypesService;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@Autowired
EmployeeService employeeService;

@Autowired
HardwareService hardwareService;

@Autowired
HardwareTypesService hardwareTypesService;

@Autowired
HardwareShipmentService hardwareShipmentService;

@Autowired
RequiredHardwareService requiredHardwareService;

@Autowired
EmailService emailService;

public class InventoryManagerService {

    // Méto.do pra consultar a demanda do mês e disparar alerta caso supere disponibilidade em estoque OU esgote o estoque mínimo de um tipo de equipamento
    public List<RequiredHardwareResponseDTO> checkMonthlyInventoryDemand() {

        //Usa méto.do do Service de Gustavo
        List<EmployeeResponseDTO> newEmployees = employeeService.getEmployeesByContractStartThisMonth(Date currentDate);
        List<RequiredHardwareResponseDTO> presentMonthRequiredHardwareTypes = requiredHardwareService.listAllMonthlyRequiredHardwareTypes(newEmployees);
        // Descobrir como eu vou transformar uma lista de requiredHardwareService em algo quantificável. O system.out.println deve envolver um @Override no print talvez...?
        // Aqui provavelmente vai ter que usar um lambda -- pesquisar como faz depois:
        System.out.println("This month's new employees require the following equipment: " + hardwareTypesService.findListHardwareTypeById(monthlyRequiredHardwareTypes));

        // Ver como fazer pra checar se, em cada hardwareType necessária no mês, existem itens disponíveis no estoque. Ativar gatilho de e-mail caso: A) não haja disponibilidade em estoque, *OU* B) caso seja necessário comprar para não ficar sem o estoque mínimo (pega o valor de Minimum_Stock para o ID_Type específico na tabela)
        if (monthlyRequiredHardwareTypes >= hardwareTypesService.findAvailableHardwareTypeAmount() || requiredHardware) {
            // Condição de disparo de alerta atingido! Imagino que o méto.do pra mandar e-mail deve receber como argumento um objeto do tipo HardwareTypes pra incluir em algum campo do e-mail que o equipamento X está em falta.
            // usar o méto.do que Stefany está preparando:
            emailService.notifyNeedForReplenishment(HardwareTypes scarceSupplyHardwareType);
        }

        return presentMonthRequiredHardwareTypes;
    }

    public Integer predictShippingTime (Long id_Loan) {
        HardwareMovement predictedShipping = hardwareShipmentService.getHardwareMovementById(id_Loan);
        String region = predictedShipping.getRegion();

        Integer waitingTimeInDays;
        switch (region) {
            case "Sudeste":
                waitingTimeInDays = 6;
                break;
            case "Sul":
                waitingTimeInDays = 5;
                break;
            case "Centro-Oeste":
                waitingTimeInDays = 8;
                break;
            case "Nordeste":
                waitingTimeInDays = 11;
                break;
            case "Norte":
                waitingTimeInDays = 14;
                break;
            default:
                System.out.println("Unspecified Region given.");
                break;
        }
        if (hardwareService.isSecurityCertified(hardwareShipmentService.getHardwareIdByLoan_Id())) {
            waitingTimeInDays += 30; // Assume-se que para uma máquina ser homologada deve levar mais 30 dias. Na verdade, talvez seja melhor criar um status pra isso com o enum de Hardware Status, já que na verdade se uma máquina "já está homologada" não tem por que demorar mais 30 dias (ou qualquer quantidade de dias na verdade) pra entregar.
        }
        return waitingTimeInDays;
    }

}
