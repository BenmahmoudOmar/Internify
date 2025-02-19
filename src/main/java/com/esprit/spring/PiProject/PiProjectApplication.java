package com.esprit.spring.PiProject;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class PiProjectApplication {

	public static void main(String[] args) {
		SpringApplication.run(PiProjectApplication.class, args);
	}

}
