package com.project.moniterservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class MoniterServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(MoniterServiceApplication.class, args);
	}

}
