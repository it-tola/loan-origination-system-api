package com.it_tola.loan_origination_system;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class LoanOriginationSystemctlApplication {

	static void main(String[] args) {
		SpringApplication.run(LoanOriginationSystemctlApplication.class, args);
	}

}
