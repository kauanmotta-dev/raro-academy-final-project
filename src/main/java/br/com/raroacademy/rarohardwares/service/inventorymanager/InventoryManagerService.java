package br.com.raroacademy.rarohardwares.service.inventorymanager;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

import br.com.raroacademy.rarohardwares.exceptions.hardware.HardwareShipmentNotFoundException;
import br.com.raroacademy.rarohardwares.exceptions.address.InvalidRegionException;
import br.com.raroacademy.rarohardwares.exceptions.hardware.HardwareTypeNotFoundException;
import lombok.RequiredArgsConstructor;

import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.Hardware;
import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.HardwareStatus;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwareshipment.identity.HardwareShipment;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.dto.HardwareAvailabilityResponseDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.entity.HardwareTypes;
import br.com.raroacademy.rarohardwares.domain.hardware.requiredhardware.entity.RequiredHardware;
import br.com.raroacademy.rarohardwares.domain.inventorymanager.dto.InventoryManagerResponseDTO;
import br.com.raroacademy.rarohardwares.domain.inventorymanager.dto.InventoryStatisticsResponseDTO;
import br.com.raroacademy.rarohardwares.domain.inventorymanager.dto.PredictShippingTimeDTO;
import br.com.raroacademy.rarohardwares.exceptions.address.InvalidRegionException;
import br.com.raroacademy.rarohardwares.exceptions.hardware.HardwareShipmentNotFoundException;
import br.com.raroacademy.rarohardwares.exceptions.hardware.HardwareTypeNotFoundException;
import br.com.raroacademy.rarohardwares.repository.hardware.*;
import br.com.raroacademy.rarohardwares.service.email.EmailService;
import br.com.raroacademy.rarohardwares.service.hardware.HardwareTypesService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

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

        List<RequiredHardware> requiredHardwares = getAllNewRequiredHardware();

        Map<Long, Integer> inventoryIdTypeAndQuantityList = addEachTypeIdQuantity(requiredHardwares);
        List<InventoryManagerResponseDTO> responseDto = verifyIfTypeIdStockMeetsDemand(inventoryIdTypeAndQuantityList);
        return verifyIfTypeIdStockMeetsDemand(inventoryIdTypeAndQuantityList);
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

    private List<InventoryManagerResponseDTO> verifyIfTypeIdStockMeetsDemand(Map<Long, Integer> inventoryIdTypeAndQuantityMap) {
        List<InventoryManagerResponseDTO> responseDTOList = new ArrayList<>();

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
                .map((hardware) -> hardware.getSerialNumber())
                .toList();
        HardwareAvailabilityResponseDTO response = new HardwareAvailabilityResponseDTO(availableHardware.size(), entity.get(), availableHardwaresById);
        return response;
    }

    private boolean isMinimumStockEnforcedForTypeId(HardwareAvailabilityResponseDTO dto, Integer quantityNeeded) {
        Integer minimumStock = dto.hardwareTypes().getMinimumStock();
        boolean isMinimumStockEnough = dto.availableAmount() - quantityNeeded >= minimumStock;
        if (!isMinimumStockEnough) {
            return true;
        }
            return false;
    }

    public PredictShippingTimeDTO predictShippingTime(Long hardwareShipmentId) {
        Optional<HardwareShipment> predictedShipping = hardwareShipmentRepository.findById(hardwareShipmentId);
        if (predictedShipping.isEmpty()) {
            throw new HardwareShipmentNotFoundException("The ID provided does not match any shipment.");
        }
        String region = predictedShipping
                .get()
                .getEmployee()
                .getAddresses()
                .get(0)
                .getRegion();

        int waitingTimeInDays;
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
                throw new InvalidRegionException("Unspecified Region given.");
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

    public InventoryStatisticsResponseDTO getHardwareStatistics(Long hardwareIdType) {

        HardwareTypes hardwareType = hardwareTypesRepository
                .findById(hardwareIdType)
                .orElseThrow(() -> new HardwareTypeNotFoundException("No Hardware type match found for the given ID."));

        LocalDate sixMonthsAgo = LocalDate.now().minusMonths(6);

        Double avgRestockTime = calculateAverageRestockTime(hardwareType, sixMonthsAgo);
        Double avgConsumptionTime = calculateAverageStockConsumptionTime(hardwareType, sixMonthsAgo);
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

    private Double calculateAverageRestockTime(HardwareTypes hardwareType, LocalDate sinceDate) {
        Map<String, List<Hardware>> hardwaresByRegion = new HashMap<>();
        hardwaresByRegion.put("Sudeste", List.of());
        hardwaresByRegion.put("Sul", List.of());
        hardwaresByRegion.put("Centro-Oeste", List.of());
        hardwaresByRegion.put("Nordeste", List.of());
        hardwaresByRegion.put("Norte", List.of());
        List<Hardware> hardwareList = hardwareRepository.findByPurchaseDateAfterAndIdType(sinceDate, hardwareType);
        int totalAmountOfHardware = hardwareList.size();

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

        double averageOfDaysToRestock = (double) totalDaysOfAllRegions / totalAmountOfHardware;

        return averageOfDaysToRestock;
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
        List<HardwareShipment> hardwareShipmentList = hardwareShipmentRepository.findShipmentsForAverageStockConsumption(sinceDate.atStartOfDay(), hardwareType);
        if (hardwareShipmentList.isEmpty()) {
            return 0.0;
        }

        double avreageMonthlyHardwareShipment = (double) hardwareShipmentList.size() / 6;

        long currentStock = hardwareRepository.countByIdType_IdTypeAndStatusIn(hardwareType.getIdType(), List.of(HardwareStatus.AVAILABLE));
        // Vejo quanto tem no estoque hoje
        // Vejo quanto tempo o que tem no estoque hoje duraria, considerando a média calculada inicialmente
        double timeToConsumeCurrentStockInMonths = currentStock / avreageMonthlyHardwareShipment;
        return timeToConsumeCurrentStockInMonths;
    }

}

