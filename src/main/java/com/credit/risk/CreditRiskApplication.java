package com.credit.risk;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class CreditRiskApplication {

	public static void main(String[] args) {
		SpringApplication.run(CreditRiskApplication.class, args);
	}

}
