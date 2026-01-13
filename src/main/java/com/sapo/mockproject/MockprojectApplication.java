package com.sapo.mockproject;

import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
@EnableAsync
public class MockprojectApplication {

	public static void main(String[] args) {
		SpringApplication.run(MockprojectApplication.class, args);
	}

}
