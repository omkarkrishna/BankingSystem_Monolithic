package com.bankingsystem.main;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@SpringBootApplication(scanBasePackages = "com.bankingsystem")
@EnableMongoRepositories(basePackages = "com.bankingsystem.repository")
public class BankingSystemMonolithicApplication {

	public static void main(String[] args) {
		SpringApplication.run(BankingSystemMonolithicApplication.class, args);
        System.out.println("Monolithic Banking System Application is up!");
	}

}
