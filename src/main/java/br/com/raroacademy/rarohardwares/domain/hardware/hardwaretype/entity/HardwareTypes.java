package br.com.raroacademy.rarohardwares.domain.hardware.hardwaretype.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name ="hardware_types")
public class HardwareTypes {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id_type;
        private String name;
        private Integer minimum_stock;
    }
