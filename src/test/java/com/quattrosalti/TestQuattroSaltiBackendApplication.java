package com.quattrosalti;

import org.springframework.boot.SpringApplication;

public class TestQuattroSaltiBackendApplication {

	public static void main(String[] args) {
		SpringApplication.from(QuattroSaltiBackendApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
