package com.sneha.banking.config;

import com.sneha.banking.account.Account;
import com.sneha.banking.account.AccountRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.math.BigDecimal;

/**
 * Seeds two demo accounts on startup (skipped under the prod profile) so the
 * REST and GraphQL APIs have data to return out of the box.
 */
@Configuration
@Profile("!prod")
public class DataSeeder {

    @Bean
    CommandLineRunner seedAccounts(AccountRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.save(new Account("CA1000000001", "Ada Lovelace", "CAD", new BigDecimal("2500.00")));
                repository.save(new Account("CA1000000002", "Alan Turing", "CAD", new BigDecimal("500.00")));
            }
        };
    }
}
