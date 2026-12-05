package com.infornics.sordian;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class SordianApplication {

	public static void main(String[] args) {
		SpringApplication.run(SordianApplication.class, args);
	}

}
