package br.com.raroacademy.rarohardwares.domain.hardware.hardware.mapper;

import br.com.raroacademy.rarohardwares.domain.hardware.hardware.dto.HardwareResponseDTO;
import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.Hardware;
import br.com.raroacademy.rarohardwares.domain.hardware.hardware.entity.HardwareStatus;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Map;

@Component
public class HardwareMapper {

   public HardwareResponseDTO toResponse (Hardware hardware){

       return new HardwareResponseDTO(
               hardware.getSerialNumber(),
               hardware.getModel(),
               hardware.getBrand(),
               hardware.getDateAcquisition(),
               hardware.getSpecifications(),
               hardware.getUsageTime(),
               hardware.getStatus()
       );
   }
}