package com.tallervs;

import org.springframework.boot.SpringApplication;

public class TestTallervsApiApplication {

	public static void main(String[] args) {
		SpringApplication.from(TallervsApiApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
