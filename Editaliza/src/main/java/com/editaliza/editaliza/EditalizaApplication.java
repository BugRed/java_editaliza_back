package com.editaliza.editaliza;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class EditalizaApplication {

	public static void main(String[] args) {
		SpringApplication.run(EditalizaApplication.class, args);
	}

}
