package com.RideService;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication
public class RideService {

	public static void main(String[] args) {
		SpringApplication.run(RideService.class, args);
	}
}
