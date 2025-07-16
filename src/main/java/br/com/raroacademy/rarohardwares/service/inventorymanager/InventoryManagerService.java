package br.com.raroacademy.rarohardwares.service.inventorymanager;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;

import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.Hardware;
import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.HardwareStatus;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwareshipment.identity.HardwareShipment;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.dto.HardwareAvailabilityResponseDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.entity.HardwareTypes;
import br.com.raroacademy.rarohardwares.domain.hardware.requiredhardware.entity.RequiredHardware;
import br.com.raroacademy.rarohardwares.domain.inventorymanager.dto.InventoryManagerResponseDTO;
import br.com.raroacademy.rarohardwares.domain.inventorymanager.dto.InventoryStatisticsResponseDTO;
import br.com.raroacademy.rarohardwares.domain.inventorymanager.dto.PredictShippingTimeDTO;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareRepository;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareShipmentRepository;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareTypesRepository;
import br.com.raroacademy.rarohardwares.repository.hardware.RequiredHardwareRepository;
import br.com.raroacademy.rarohardwares.service.email.EmailService;
import br.com.raroacademy.rarohardwares.service.hardware.HardwareService;
import br.com.raroacademy.rarohardwares.service.hardware.HardwareShipmentService;
import br.com.raroacademy.rarohardwares.service.hardware.HardwareTypesService;


public class InventoryManagerService {
//    @Autowired
//    EmployeeService employeeService;

    @Autowired
    HardwareService hardwareService;

    @Autowired
    HardwareTypes hardwareTypes;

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
   @Autowired
   EmailService emailService;

    // Méto.do pra consultar a demanda do mês e disparar alerta caso supere disponibilidade em estoque OU comprometa o estoque mínimo para um tipo de equipamento
    public List<InventoryManagerResponseDTO> checkMonthlyInventoryDemand(String userEmail) {

        List<RequiredHardware> requiredHardwares = getAllNewRequiredHardware();

        Map<Long, Integer> inventoryIdTypeAndQuantityList = addEachTypeIdQuantity(requiredHardwares);
        List<InventoryManagerResponseDTO> responseDto = verifyIfTypeIdStockMeetsDemand(inventoryIdTypeAndQuantityList, userEmail);
        return responseDto;
    }


    private List<RequiredHardware> getAllNewRequiredHardware() {
        List<RequiredHardware> requiredHardwares = requiredHardwareRepository.findAll();
        return requiredHardwares;
    }

    private Map<Long, Integer> addEachTypeIdQuantity(List<RequiredHardware> requiredHardwares) {
        Map<Long, Integer> inventoryIdTypeAndQuantityMap = new HashMap<>(); // Map vazio

        for (RequiredHardware requiredHardware : requiredHardwares) {
            Long currentIdType = requiredHardware.getIdHardwareTypes().getIdType();
            Integer currentQuantity = requiredHardware.getQuantityNeeded();

            boolean doesCurrentIdTypeAlreadyExist = inventoryIdTypeAndQuantityMap
                    .entrySet()
                    .stream()
                    .anyMatch((Map.Entry<Long, Integer> eachOne) -> eachOne.getKey() == currentIdType);

            if (doesCurrentIdTypeAlreadyExist) {
                int newQuantity = inventoryIdTypeAndQuantityMap.get(currentIdType) + currentQuantity;
                inventoryIdTypeAndQuantityMap.put(currentIdType, newQuantity);
            } else {
                inventoryIdTypeAndQuantityMap.put(currentIdType, currentQuantity);
            }
        }

        return inventoryIdTypeAndQuantityMap;

    }

    private List<InventoryManagerResponseDTO> verifyIfTypeIdStockMeetsDemand(Map<Long, Integer> inventoryIdTypeAndQuantityMap, String userEmail) {
        List<InventoryManagerResponseDTO> responseDTOList = List.of();

        inventoryIdTypeAndQuantityMap.entrySet().forEach((Map.Entry<Long, Integer> eachOne) -> {
            Long type_id = eachOne.getKey();
            Integer currentQuantity = eachOne.getValue();

            HardwareAvailabilityResponseDTO dto = findAvailableHardwareTypeAmount(type_id);
            int availableAmount = dto.availableAmount();

            boolean isStockEnough = availableAmount >= currentQuantity;
            if (isStockEnough) {
                boolean isMinimumStockEnforced = isMinimumStockEnforcedForTypeId(dto, currentQuantity);
                if (!isMinimumStockEnforced) {
                    Integer currentStock = dto.availableAmount() - currentQuantity;
                    Integer amountToBuy = dto.hardwareTypes().getMinimumStock() - currentStock;
                    InventoryManagerResponseDTO hardwareTypeDTO = new InventoryManagerResponseDTO(type_id, dto.hardwareTypes().getName(), dto.availableAmount(), amountToBuy);
                    responseDTOList.add(hardwareTypeDTO);
                }

            } else {
                Integer currentStock = dto.availableAmount() - currentQuantity;
                Integer amountToBuy = dto.hardwareTypes().getMinimumStock() - currentStock;
                InventoryManagerResponseDTO hardwareTypeDTO = new InventoryManagerResponseDTO(type_id, dto.hardwareTypes().getName(), dto.availableAmount(), amountToBuy);
                responseDTOList.add(hardwareTypeDTO);

            }
        });

        boolean isThereAnyHardwareToBuy = responseDTOList.size() > 0;
        if (isThereAnyHardwareToBuy) {
            // Condição de disparo de alerta atingido! Imagino que o méto.do pra mandar e-mail deve receber como argumento um objeto do tipo HardwareTypes pra incluir em algum campo do e-mail que o equipamento X está em falta.
            // usar o méto.do que Stefany está preparando:
            emailService.notifyNeedForReplenishment(userEmail);
        }
        return responseDTOList;
    }

    private HardwareAvailabilityResponseDTO findAvailableHardwareTypeAmount(Long hardwareTypeId) {
        Optional<HardwareTypes> entity = hardwareTypesRepository.findById(hardwareTypeId);
        hardwareTypesService.checkForHardwareTypeExistence(entity);

        List<Hardware> availableHardware = hardwareRepository.findById_type_IdTypeAndStatus(hardwareTypeId, HardwareStatus.AVAILABLE);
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
        Boolean isUndergoingSecurityCertification = predictedShipping
                .get()
                .getHardware()
                .getStatus() == HardwareStatus.UNDERGOING_SECURITY_CERTIFICATION;
        if (isUndergoingSecurityCertification) {
            waitingTimeInDays += 5;
        }

        long daysSpentInTransit = 0;
        Boolean isTransitInbound = predictedShipping.get().getHardwareShipping() != null;
        if (isTransitInbound) {
            daysSpentInTransit = ChronoUnit.DAYS.between(LocalDateTime.now(), predictedShipping.get().getHardwareShipping());
        } else {
            daysSpentInTransit = ChronoUnit.DAYS.between(LocalDateTime.now(), predictedShipping.get().getHardwareMovement().getDateTimeRequest());
        }
            int daysUntilTransitEnd = (int) (waitingTimeInDays - Math.abs(daysSpentInTransit));

            PredictShippingTimeDTO responseDTO = new PredictShippingTimeDTO(daysUntilTransitEnd);
            return responseDTO;

    }


        public InventoryStatisticsResponseDTO getHardwareStatistics (Long hardwareIdType){

            HardwareTypes hardwareType = hardwareTypesRepository
                    .findById(hardwareIdType)
                    .orElseThrow(() -> new RuntimeException("No Hardware type match found for the given ID."));

            LocalDate sixMonthsAgo = LocalDate.now().minusMonths(6);

            Double avgRestockTime = calculateAverageRestockTime(hardwareIdType, sixMonthsAgo);
            Double avgConsumptionTime = calculateAverageStockConsumptionTime(hardwareTypes, sixMonthsAgo);
            Map<String, Integer> avgShippingTime = getShippingTimeByRegion();
            Double defectiveRate = calculateDefectiveRate(hardwareIdType);

            return new InventoryStatisticsResponseDTO(
                    hardwareType.getName(),
                    avgRestockTime,
                    avgConsumptionTime,
                    avgShippingTime,
                    defectiveRate
            );
        }

        private Double calculateAverageRestockTime (Long hardwareTypeId, LocalDate sinceDate){
            List<Hardware> allHardwaresOfCurrentType = hardwareRepository.findById_type_IdType(hardwareTypeId);
            Integer quantityOfHardware = allHardwaresOfCurrentType.size();
            if (quantityOfHardware == 0) {
                return 0.0;
            }
            List<LocalDate> dateAcquisitionList = allHardwaresOfCurrentType
                    .stream()
                    .map((Hardware hardware) -> hardware.getDateAcquisition())
                    .toList();
            Integer totalTimeOfMonths = 0;
            for (int i = 1; i < dateAcquisitionList.size(); i++) {
                LocalDate startDate = dateAcquisitionList.get(i - 1);
                LocalDate endDate = dateAcquisitionList.get(i);
                int diffInMonths = (int) ChronoUnit.MONTHS.between(startDate, endDate);
                totalTimeOfMonths += diffInMonths;
            }
            if (totalTimeOfMonths == 0) {
                totalTimeOfMonths = 1;
            }
            double result = (double) (totalTimeOfMonths / quantityOfHardware);
            return result;
        }

        private Map<String, Integer> getShippingTimeByRegion () {
            Map<String, Integer> waitingTimeByRegion = new HashMap<>();
            waitingTimeByRegion.put("Sudeste", 6);
            waitingTimeByRegion.put("Sul", 5);
            waitingTimeByRegion.put("Centro-Oeste", 8);
            waitingTimeByRegion.put("Nordeste", 11);
            waitingTimeByRegion.put("Norte", 14);
            return waitingTimeByRegion;
        }

        private Double calculateDefectiveRate (Long hardwareTypeId){
            long defectiveCount = hardwareRepository.countByIdType_IdTypeAndStatus(hardwareTypeId, HardwareStatus.DAMAGED);
            long totalCount = hardwareRepository.countByIdType_IdType(hardwareTypeId);
            if (totalCount == 0) {
                return 0.0;
            }
            return ((double) defectiveCount / totalCount);
        }

        private Double calculateAverageStockConsumptionTime (HardwareTypes hardwareType, LocalDate sinceDate){
            // Vida útil de um equipamento --> Média de vidas úteis em todos os equipamentos
            // Cada equipamento vai ter uma data e uma data de "quebrou"
            List<Hardware> allHardwaresOfCurrentType = hardwareRepository.findByDateAcquisitionAfterAndIdType(sinceDate, hardwareType);
            int quantityOfHardware = allHardwaresOfCurrentType.size();
            if (quantityOfHardware == 0) {
                throw new RuntimeException("There are no hardware of the given type in this span of time.");
            }

            int totalTimeOfMonths = 0;
            for (Hardware hardware : allHardwaresOfCurrentType) {
                LocalDate dateOutOfComission = hardware.getDateOutOfCommission();
                LocalDate dateAcquisition = hardware.getDateAcquisition();
                totalTimeOfMonths += (int) ChronoUnit.MONTHS.between(dateAcquisition, dateOutOfComission);
            }
            if (totalTimeOfMonths == 0) {
                return 9999.9;
            }
            double result = (double) (totalTimeOfMonths / quantityOfHardware);
            return result;
        }

    }

