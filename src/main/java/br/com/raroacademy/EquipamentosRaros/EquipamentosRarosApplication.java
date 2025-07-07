package br.com.raroacademy.EquipamentosRaros;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.cloud.openfeign.FeignAutoConfiguration;

@SpringBootApplication
@EnableFeignClients(basePackages = "br.com.raroacademy.EquipamentosRaros.client")
@ImportAutoConfiguration({FeignAutoConfiguration.class})
public class EquipamentosRarosApplication {

	public static void main(String[] args) {
		SpringApplication.run(EquipamentosRarosApplication.class, args);
	}
}
