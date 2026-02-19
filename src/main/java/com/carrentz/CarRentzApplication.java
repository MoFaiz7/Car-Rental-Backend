package com.carrentz;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class CarRentzApplication {

	public static void main(String[] args) {
		SpringApplication.run(CarRentzApplication.class, args);
	}

}
