package br.com.raroacademy.rarohardwares.service.stockcontrol;

import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.Hardware;
import br.com.raroacademy.rarohardwares.domain.stockcontrol.dto.StockControlRequestDTO;
import br.com.raroacademy.rarohardwares.domain.stockcontrol.dto.StockControlResponseDTO;
import br.com.raroacademy.rarohardwares.domain.stockcontrol.entity.StockControl;
import br.com.raroacademy.rarohardwares.repository.hardware.HardwareRepository;
import br.com.raroacademy.rarohardwares.repository.stockcontrolrepository.StockControlRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

//@Service
//@RequiredArgsConstructor
//public class StockControlService {
//
//    private final StockControlRepository stockControlRepository;
//    private final HardwareRepository hardwareRepository;
//
//    public StockControlResponseDTO updateStock (StockControlRequestDTO dto){
//        List<Hardware> hardwares = hardwareRepository.findBySerialNumber(dto.hardwareSerialNumber());
//
//        StockControl stock = stockControlRepository.findByHardware(hardwares);
//        if( stock == null) {
//            new StockControl();
//            stock.setHardware(hardwares);
//            stock.setQuantity(dto.quantity());
//            stock.setMinimumQuantity(dto.minimumQuantity());
//            stock.setLastEntryDate(LocalDate.now());
//            //atualizar com atributos do StockControl
//        }
//    }
//}
