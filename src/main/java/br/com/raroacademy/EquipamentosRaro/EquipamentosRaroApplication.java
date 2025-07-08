package br.com.raroacademy.EquipamentosRaro;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.cloud.openfeign.FeignAutoConfiguration;

@SpringBootApplication
@EnableFeignClients(basePackages = "br.com.raroacademy.EquipamentosRaros.client")
@ImportAutoConfiguration({FeignAutoConfiguration.class})
public class EquipamentosRaroApplication {

	public static void main(String[] args) {
		SpringApplication.run(EquipamentosRaroApplication.class, args);
	}
}
