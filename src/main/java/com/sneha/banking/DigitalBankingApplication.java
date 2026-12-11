package com.sneha.banking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the Digital Banking microservice.
 *
 * <p>The service is stateless (JWT-secured), independently deployable and
 * container-ready, following microservice patterns. It exposes both REST and
 * GraphQL APIs over accounts and payments.</p>
 */
@SpringBootApplication
public class DigitalBankingApplication {

    public static void main(String[] args) {
        SpringApplication.run(DigitalBankingApplication.class, args);
    }
}
