package com.studhelp.StudToSELL;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EnableJpaRepositories("com.studhelp.StudToSELL.repository")
//@EntityScan("com.studhelp.StudToSELL.entity")
public class StudToSellApplication {

	public static void main(String[] args) {
		SpringApplication.run(StudToSellApplication.class, args);
	}

}
