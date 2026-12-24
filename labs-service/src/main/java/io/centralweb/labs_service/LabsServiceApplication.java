package io.centralweb.labs_service;

import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.security.autoconfigure.UserDetailsServiceAutoConfiguration;
import org.springframework.context.annotation.Bean;

@SpringBootApplication(exclude = { UserDetailsServiceAutoConfiguration.class })
public class LabsServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(LabsServiceApplication.class, args);
	}

	@Bean
	public ApplicationRunner initializeRabbitMQ(AmqpAdmin amqpAdmin) {
		return args -> amqpAdmin.initialize();
	}
}
