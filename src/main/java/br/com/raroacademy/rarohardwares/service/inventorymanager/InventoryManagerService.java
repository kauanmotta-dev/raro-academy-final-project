package br.com.raroacademy.rarohardwares.service.inventorymanager;

import br.com.raroacademy.rarohardwares.domain.employee.entity.Employee;
import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.Hardware;
import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.HardwareStatus;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaremovement.entity.HardwareMovement;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwareshipment.dto.HardwareShipmentResponseDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwareshipment.identity.HardwareShipment;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.dto.HardwareAvailabilityResponseDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.entity.HardwareTypes;
import br.com.raroacademy.rarohardwares.domain.hardware.requiredhardware.entity.RequiredHardware;
import br.com.raroacademy.rarohardwares.domain.inventorymanager.dto.InventoryManagerResponseDTO;
import br.com.raroacademy.rarohardwares.domain.inventorymanager.dto.PredictShippingTimeDTO;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareRepository;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareShipmentRepository;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareTypesRepository;
import br.com.raroacademy.rarohardwares.repository.hardware.RequiredHardwareRepository;
import br.com.raroacademy.rarohardwares.service.hardware.HardwareService;
import br.com.raroacademy.rarohardwares.service.hardware.HardwareShipmentService;
import br.com.raroacademy.rarohardwares.service.hardware.HardwareTypesService;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Optional;


public class InventoryManagerService {
//    @Autowired
//    EmployeeService employeeService;

    @Autowired
    HardwareService hardwareService;

    @Autowired
    HardwareTypesService hardwareTypesService;

    @Autowired
    HardwareTypesRepository hardwareTypesRepository;

    @Autowired
    HardwareShipmentService hardwareShipmentService;

    @Autowired
    RequiredHardwareRepository requiredHardwareRepository;

    @Autowired
    HardwareRepository hardwareRepository;

    @Autowired
    HardwareShipmentRepository hardwareShipmentRepository;

//    @Autowired
//    RequiredHardwareService requiredHardwareService;
//
//    @Autowired
//    EmailService emailService;

    @Data
    @AllArgsConstructor
    private class InventoryIdTypeAndQuantity {
        public long idType; // id 1, ou seja, mouse
        public int quantity; // eu preciso de 7
    }

    // Méto.do pra consultar a demanda do mês e disparar alerta caso supere disponibilidade em estoque OU esgote o estoque mínimo de um tipo de equipamento
    public List<InventoryManagerResponseDTO> checkMonthlyInventoryDemand() {

        List<Employee> newEmployees = getNewEmployees();
        List<RequiredHardware> requiredHardwares = getAllNewRequiredHardware(newEmployees);
        List<InventoryIdTypeAndQuantity> inventoryIdTypeAndQuantityList = addEachTypeIdQuantity(requiredHardwares);
        List<InventoryManagerResponseDTO> responseDto = verifyIfTypeIdStockMeetsDemand(inventoryIdTypeAndQuantityList);
        return responseDto;


//        // VER DISPONIBILIDADE NO ESTOQUE
//        // VERIFICAR MINIMUM STOCK
//        if (monthlyRequiredHardwareTypes >= hardwareTypesService.findAvailableHardwareTypeAmount() || requiredHardware) {
//            // Condição de disparo de alerta atingido! Imagino que o méto.do pra mandar e-mail deve receber como argumento um objeto do tipo HardwareTypes pra incluir em algum campo do e-mail que o equipamento X está em falta.
//            // usar o méto.do que Stefany está preparando:
//            emailService.notifyNeedForReplenishment(scarceSupplyHardwareType);
//        }
//
//        return presentMonthRequiredHardwareTypes;
    }

    //Usa méto.do do Service de Gustavo
    private List<Employee> getNewEmployees() {
        // var currentDate = new Date();
        // List<Employee> newEmployees = employeeService.getEmployeesByContractStartThisMonth(currentDate);
        Employee mockedEmployee = new Employee();
        List<Employee> newEmployees = List.of(mockedEmployee);
        return newEmployees.stream().toList();
    }

    private List<RequiredHardware> getAllNewRequiredHardware(List<Employee> newEmployees) {
        var allEmployeeIds = newEmployees.stream().map((Employee e) -> e.getId());
        List<RequiredHardware> requiredHardwares = requiredHardwareRepository.findByIdEmployeeIn(allEmployeeIds.toList());

        return requiredHardwares;
    }

    private List<InventoryIdTypeAndQuantity> addEachTypeIdQuantity(List<RequiredHardware> requiredHardwares) {
        List<InventoryIdTypeAndQuantity> inventoryIdTypeAndQuantityList = List.of(); // Lista vazia

        for (RequiredHardware requiredHardware : requiredHardwares) {
            InventoryIdTypeAndQuantity currentRequiredHardwareTypeQuantity = new InventoryIdTypeAndQuantity(requiredHardware.getIdHardwareTypes().getIdType(), requiredHardware.getQuantityNeeded());
            Optional<InventoryIdTypeAndQuantity> optionalInventoryIdTypeAndQuantity = inventoryIdTypeAndQuantityList
                    .stream()
                    .filter((InventoryIdTypeAndQuantity i) -> i.getIdType() == currentRequiredHardwareTypeQuantity.getIdType())
                    .findFirst();

            if (optionalInventoryIdTypeAndQuantity.isPresent()) {
                InventoryIdTypeAndQuantity inventoryIdTypeAndQuantity = optionalInventoryIdTypeAndQuantity.get();
                int oldQuantity = inventoryIdTypeAndQuantity.getQuantity();
                int currentQuantity = currentRequiredHardwareTypeQuantity.getQuantity();
                inventoryIdTypeAndQuantity.setQuantity(oldQuantity + currentQuantity);
            } else {
                inventoryIdTypeAndQuantityList.add(currentRequiredHardwareTypeQuantity);
            }
        }

        return inventoryIdTypeAndQuantityList;

    }

    private List<InventoryManagerResponseDTO> verifyIfTypeIdStockMeetsDemand(List<InventoryIdTypeAndQuantity> inventoryIdTypeAndQuantityList) {
        List<InventoryManagerResponseDTO> responseDTOList = List.of();

        for (InventoryIdTypeAndQuantity inventoryIdTypeAndQuantity : inventoryIdTypeAndQuantityList) {
            Long type_id = (long) inventoryIdTypeAndQuantity.getIdType();

            HardwareAvailabilityResponseDTO dto = findAvailableHardwareTypeAmount(type_id);
            int availableAmount = dto.availableAmount();

            boolean isStockEnough = availableAmount >= inventoryIdTypeAndQuantity.getQuantity();
            if (isStockEnough) {
                // Deu tudo certo
                boolean isMinimumStockEnforced = isMinimumStockEnforcedForTypeId(dto, inventoryIdTypeAndQuantity.getQuantity());
                if (!isMinimumStockEnforced) {
                    Integer currentStock = dto.availableAmount() - inventoryIdTypeAndQuantity.getQuantity();
                    Integer amountToBuy = dto.hardwareTypes().getMinimumStock() - currentStock;
                    InventoryManagerResponseDTO hardwareTypeDTO = new InventoryManagerResponseDTO(type_id, dto.hardwareTypes().getName(), dto.availableAmount(), amountToBuy);
                    responseDTOList.add(hardwareTypeDTO);
                }

            } else {
                Integer currentStock = dto.availableAmount() - inventoryIdTypeAndQuantity.getQuantity();
                Integer amountToBuy = dto.hardwareTypes().getMinimumStock() - currentStock;
                InventoryManagerResponseDTO hardwareTypeDTO = new InventoryManagerResponseDTO(type_id, dto.hardwareTypes().getName(), dto.availableAmount(), amountToBuy);
                responseDTOList.add(hardwareTypeDTO);

            }
        }
        boolean isThereAnyHardwareToBuy = responseDTOList.size() > 0;
        if (isThereAnyHardwareToBuy) {
            // Condição de disparo de alerta atingido! Imagino que o méto.do pra mandar e-mail deve receber como argumento um objeto do tipo HardwareTypes pra incluir em algum campo do e-mail que o equipamento X está em falta.
            // usar o méto.do que Stefany está preparando:
            // emailService.notifyNeedForReplenishment(scarceSupplyHardwareType);
        }
        return responseDTOList;
    }

    private HardwareAvailabilityResponseDTO findAvailableHardwareTypeAmount(Long hardwareTypeId) {
        Optional<HardwareTypes> entity = hardwareTypesRepository.findById(hardwareTypeId);
        hardwareTypesService.checkForHardwareTypeExistence(entity);

        List<Hardware> availableHardware = hardwareRepository.findById_type_IdAndStatus(hardwareTypeId, HardwareStatus.AVAILABLE);
        List<String> availableHardwaresById = availableHardware.stream().map((hardware) -> hardware.getSerialNumber()).toList(); // OBS.: SERIAL NUMBER NÃO É UMA CHAVE PRIMÁRIA! Tem que mudar a tabela no arquivo Hardware.java pra ficar em linha com o MER. (O número de série identifica um equipamento dentro de uma fabricante, mas como vários equipamentos diferentes são armazenados na tabela Hardware, nada impede que duas fabricantes criem equipamentos com o mesmo número de série)
        HardwareAvailabilityResponseDTO response = new HardwareAvailabilityResponseDTO(availableHardware.size(), entity.get(), availableHardwaresById);
        return response;
    }

    private boolean isMinimumStockEnforcedForTypeId(HardwareAvailabilityResponseDTO dto, Integer quantityNeeded) {
        Integer minimumStock = dto.hardwareTypes().getMinimumStock();
        boolean isMinimumStockEnough = dto.availableAmount() - quantityNeeded >= minimumStock;
        if (!isMinimumStockEnough) {
            return true;
        } else {
            return false;
        }
    }

    public PredictShippingTimeDTO predictShippingTime(Long hardwareShipmentId) {
        Optional<HardwareShipment> predictedShipping = hardwareShipmentRepository.findById(hardwareShipmentId);
        if (predictedShipping.isEmpty()) {
            throw new RuntimeException("The ID provided does not match any shipment.");
        }
        String region = predictedShipping
                .get()
                .getEmployee()
                .getAddresses()
                .get(0)
                .getRegion();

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
                throw new RuntimeException("Unspecified Region given.");
        }
        Boolean isUndergoingSecurityCertification = predictedShipping.get().getHardware().getStatus() == HardwareStatus.UNDERGOING_SECURITY_CERTIFICATION;
        if (isUndergoingSecurityCertification) {
            waitingTimeInDays += 30; // Assume-se que para uma máquina ser homologada deve levar mais 30 dias. Na verdade, talvez seja melhor criar um status pra isso com o enum de Hardware Status, já que na verdade se uma máquina "já está homologada" não tem por que demorar mais 30 dias (ou qualquer quantidade de dias na verdade) pra entregar.
        }
        PredictShippingTimeDTO responseDTO = new PredictShippingTimeDTO(waitingTimeInDays);
        return responseDTO;
    }

}
