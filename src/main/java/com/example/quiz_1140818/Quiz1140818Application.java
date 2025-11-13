package com.example.quiz_1140818;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;

@SpringBootApplication(exclude = SecurityAutoConfiguration.class)
public class Quiz1140818Application {

	public static void main(String[] args) {
		SpringApplication.run(Quiz1140818Application.class, args);
	}

}
