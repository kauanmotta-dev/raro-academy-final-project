package br.com.raroacademy.rarohardwares.service.inventorymanager;

import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.Hardware;
import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.HardwareStatus;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwareshipment.identity.HardwareShipment;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.dto.HardwareAvailabilityResponseDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.entity.HardwareTypes;
import br.com.raroacademy.rarohardwares.domain.hardware.requiredhardware.entity.RequiredHardware;
import br.com.raroacademy.rarohardwares.domain.inventorymanager.dto.InventoryManagerResponseDTO;
import br.com.raroacademy.rarohardwares.domain.inventorymanager.dto.InventoryStatisticsResponseDTO;
import br.com.raroacademy.rarohardwares.domain.inventorymanager.dto.PredictShippingTimeDTO;
import br.com.raroacademy.rarohardwares.exception.address.InvalidRegionException;
import br.com.raroacademy.rarohardwares.exception.hardware.HardwareShipmentNotFoundException;
import br.com.raroacademy.rarohardwares.exception.hardware.HardwareTypeNotFoundException;
import br.com.raroacademy.rarohardwares.repository.hardware.*;
import br.com.raroacademy.rarohardwares.service.email.EmailService;
import br.com.raroacademy.rarohardwares.service.hardware.HardwareTypesService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryManagerService {

    private final HardwareTypesService hardwareTypesService;
    private final HardwareTypesRepository hardwareTypesRepository;
    private final RequiredHardwareRepository requiredHardwareRepository;
    private final HardwareRepository hardwareRepository;
    private final HardwareShipmentRepository hardwareShipmentRepository;
    private final HardwareMovementRepository hardwareMovementRepository;
    private final EmailService emailService;

    // Méto.do pra consultar a demanda do mês e disparar alerta caso supere disponibilidade em estoque OU comprometa o estoque mínimo para um tipo de equipamento
    public List<InventoryManagerResponseDTO> checkInventoryDemand() {
        log.info("Checking inventory demand...");

        List<RequiredHardware> requiredHardwares = getAllNewRequiredHardware();

        Map<Long, Integer> inventoryIdTypeAndQuantityList = addEachTypeIdQuantity(requiredHardwares);
        List<InventoryManagerResponseDTO> responseDto = verifyIfTypeIdStockMeetsDemand(inventoryIdTypeAndQuantityList);

        log.info("checkInventoryDemand completed with {} types needing action", responseDto.size());
        return responseDto;
    }


    private List<RequiredHardware> getAllNewRequiredHardware() {

        return requiredHardwareRepository.findAll();
    }

    private Map<Long, Integer> addEachTypeIdQuantity(List<RequiredHardware> requiredHardwares) {

        Map<Long, Integer> inventoryIdTypeAndQuantityMap = new HashMap<>(); // Map vazio

        for (RequiredHardware requiredHardware : requiredHardwares) {
            Long currentIdType = requiredHardware.getIdHardwareTypes().getIdType();
            Integer currentQuantity = requiredHardware.getQuantityNeeded();

            boolean doesCurrentIdTypeAlreadyExist = inventoryIdTypeAndQuantityMap
                    .entrySet()
                    .stream()
                    .anyMatch((Map.Entry<Long, Integer> eachOne) -> Objects.equals(eachOne.getKey(), currentIdType));

            if (doesCurrentIdTypeAlreadyExist) {
                int newQuantity = inventoryIdTypeAndQuantityMap.get(currentIdType) + currentQuantity;
                inventoryIdTypeAndQuantityMap.put(currentIdType, newQuantity);
            } else {
                inventoryIdTypeAndQuantityMap.put(currentIdType, currentQuantity);
            }
        }

        return inventoryIdTypeAndQuantityMap;

    }

    private List<InventoryManagerResponseDTO> verifyIfTypeIdStockMeetsDemand(Map<Long, Integer> inventoryIdTypeAndQuantityMap) {
        List<InventoryManagerResponseDTO> responseDTOList = new ArrayList<>();

        inventoryIdTypeAndQuantityMap.forEach((type_id, currentQuantity) -> {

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

        if (!responseDTOList.isEmpty()) {
            emailService.notifyNeedForReplenishment(responseDTOList);
        }
        return responseDTOList;
    }

    private HardwareAvailabilityResponseDTO findAvailableHardwareTypeAmount(Long hardwareTypeId) {
        Optional<HardwareTypes> entity = hardwareTypesRepository.findById(hardwareTypeId);
        hardwareTypesService.checkForHardwareTypeExistence(entity);

        List<Hardware> availableHardware = hardwareRepository.findByIdType_IdTypeAndStatus(hardwareTypeId, HardwareStatus.AVAILABLE);
        List<String> availableHardwaresById = availableHardware
                .stream()
                .map(Hardware::getSerialNumber)
                .toList();
        return new HardwareAvailabilityResponseDTO(availableHardware.size(), entity.get(), availableHardwaresById);
    }

    private boolean isMinimumStockEnforcedForTypeId(HardwareAvailabilityResponseDTO dto, Integer quantityNeeded) {
        Integer minimumStock = dto.hardwareTypes().getMinimumStock();
        return ((dto.availableAmount() - quantityNeeded) >= minimumStock);
    }

    public PredictShippingTimeDTO predictShippingTime(Long hardwareShipmentId) {
        log.info("Starting predictShippingTime for shipment ID: {}", hardwareShipmentId);

        Optional<HardwareShipment> predictedShipping = hardwareShipmentRepository.findById(hardwareShipmentId);
        if (predictedShipping.isEmpty()) {
            throw new HardwareShipmentNotFoundException("The ID provided does not match any shipment.");
        }
        String region = predictedShipping
                .get()
                .getEmployee()
                .getAddresses()
                .getFirst()
                .getRegion();

        int waitingTimeInDays = switch (region) {
            case "Sudeste" -> 6;
            case "Sul" -> 5;
            case "Centro-Oeste" -> 8;
            case "Nordeste" -> 11;
            case "Norte" -> 14;
            default -> throw new InvalidRegionException("Unspecified Region given.");
        };
        boolean isUndergoingSecurityCertification = predictedShipping
                .get()
                .getHardware()
                .getStatus() == HardwareStatus.UNDERGOING_SECURITY_CERTIFICATION;
        if (isUndergoingSecurityCertification) {
            waitingTimeInDays += 5;
        }

        long daysSpentInTransit = 0;
        boolean isTransitInbound = predictedShipping.get().getHardwareShippingDate() != null;
        if (isTransitInbound) {
            daysSpentInTransit = ChronoUnit.DAYS.between(LocalDate.now(), predictedShipping.get().getHardwareShippingDate());
        } else {
            daysSpentInTransit = ChronoUnit.DAYS.between(LocalDate.now(), predictedShipping.get().getHardwareMovement().getDateTimeRequest());
        }
        int daysUntilTransitEnd = (int) (waitingTimeInDays - Math.abs(daysSpentInTransit));

        PredictShippingTimeDTO responseDTO = new PredictShippingTimeDTO(daysUntilTransitEnd);

        log.info("predictShippingTime completed.");
        return responseDTO;

    }

    public InventoryStatisticsResponseDTO getHardwareStatistics(Long hardwareIdType) {
        log.info("Starting getHardwareStatistics for hardware type ID: {}", hardwareIdType);


        HardwareTypes hardwareType = hardwareTypesRepository
                .findById(hardwareIdType)
                .orElseThrow(() -> new HardwareTypeNotFoundException("No Hardware type match found for the given ID."));

        LocalDate sixMonthsAgo = LocalDate.now().minusMonths(6);

        Double avgRestockTime = calculateAverageRestockTime(hardwareType, sixMonthsAgo);
        Double avgConsumptionTime = calculateAverageStockConsumptionTime(hardwareType, sixMonthsAgo);
        Map<String, Integer> avgShippingTime = getShippingTimeByRegion();
        Double defectiveRate = calculateDefectiveRate(hardwareIdType);

        log.info("getHardwareStatistics completed for hardware type: {}", hardwareType.getName());
        return new InventoryStatisticsResponseDTO(
                hardwareType.getName(),
                avgRestockTime,
                avgConsumptionTime,
                avgShippingTime,
                defectiveRate
        );
    }

    private Double calculateAverageRestockTime(HardwareTypes hardwareType, LocalDate sinceDate) {
        Map<String, List<Hardware>> hardwaresByRegion = new HashMap<>();
        hardwaresByRegion.put("Sudeste", new ArrayList<>());
        hardwaresByRegion.put("Sul", new ArrayList<>());
        hardwaresByRegion.put("Centro-Oeste", new ArrayList<>());
        hardwaresByRegion.put("Nordeste", new ArrayList<>());
        hardwaresByRegion.put("Norte", new ArrayList<>());
        List<Hardware> hardwareList = hardwareRepository.findByPurchaseDateAfterAndIdType(sinceDate, hardwareType);
        int totalAmountOfHardware = hardwareList.size();
        if (totalAmountOfHardware == 0) {
            return 0.0;
        }

        for (Hardware hardware : hardwareList) {
            String region = hardware.getSupplierRegion();
            List<Hardware> correctList = hardwaresByRegion.get(region);
            correctList.add(hardware);
        }

        Map<String, Integer> regionTimeMap = getShippingTimeByRegion();

        int totalDaysOfAllRegions = 0;
        for (Map.Entry<String, List<Hardware>> hardwareByRegion : hardwaresByRegion.entrySet()) {
            String region = hardwareByRegion.getKey();
            int amountOfHardwareInRegion = hardwareByRegion.getValue().size();
            int daysOfTheRegion = regionTimeMap.get(region);
            totalDaysOfAllRegions += (amountOfHardwareInRegion * daysOfTheRegion);
        }

        return (double) totalDaysOfAllRegions / totalAmountOfHardware;
    }

    private Map<String, Integer> getShippingTimeByRegion() {
        Map<String, Integer> waitingTimeByRegion = new HashMap<>();
        waitingTimeByRegion.put("Sudeste", 6);
        waitingTimeByRegion.put("Sul", 5);
        waitingTimeByRegion.put("Centro-Oeste", 8);
        waitingTimeByRegion.put("Nordeste", 11);
        waitingTimeByRegion.put("Norte", 14);
        return waitingTimeByRegion;
    }

    private Double calculateDefectiveRate(Long hardwareTypeId) {
        long defectiveCount = hardwareRepository.countByIdType_IdTypeAndStatusIn(hardwareTypeId, List.of(HardwareStatus.DAMAGED, HardwareStatus.MAINTENANCE));
        long totalCount = hardwareRepository.countByIdType_IdType(hardwareTypeId);
        if (totalCount == 0) {
            return 0.0;
        }
        return ((double) defectiveCount / totalCount);
    }

    private Double calculateAverageStockConsumptionTime(HardwareTypes hardwareType, LocalDate sinceDate) {
        // Pega todos os hardware do tipo x (ex: mouse) que saíram da Raro nos últimos 6 meses --> E dividir por 6
        List<HardwareShipment> hardwareShipmentList = hardwareShipmentRepository.findShipmentsForAverageStockConsumption(LocalDate.from(sinceDate.atStartOfDay()), hardwareType);
        if (hardwareShipmentList.isEmpty()) {
            return 0.0;
        }

        double averageMonthlyHardwareShipment = (double) hardwareShipmentList.size() / 6;

        long currentStock = hardwareRepository.countByIdType_IdTypeAndStatusIn(hardwareType.getIdType(), List.of(HardwareStatus.AVAILABLE));
        // Vejo quanto tem no estoque hoje
        // Vejo quanto tempo o que tem no estoque hoje duraria, considerando a média calculada inicialmente
        return currentStock / averageMonthlyHardwareShipment;
    }

}

