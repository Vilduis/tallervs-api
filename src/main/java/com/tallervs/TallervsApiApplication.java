package com.tallervs;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class TallervsApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(TallervsApiApplication.class, args);
	}

}
