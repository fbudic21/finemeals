package edu.unizg.foi.diplomski.fbudic21.finemeals;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class FinemealsBackendApplication {

	static void main(String[] args) {
		SpringApplication.run(FinemealsBackendApplication.class, args);
	}

}
