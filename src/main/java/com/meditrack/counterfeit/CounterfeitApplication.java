package com.meditrack.counterfeit;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CounterfeitApplication {

	public static void main(String[] args) {
		SpringApplication.run(CounterfeitApplication.class, args);
		System.out.println("\n Counterfeit Medicine Tracker Web App Started Successfully! \n");
	}
}
