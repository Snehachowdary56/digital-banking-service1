package com.sneha.banking.account;

import com.sneha.banking.common.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class AccountService {

    private final AccountRepository repository;

    public AccountService(AccountRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Account> findAll() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Account getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Account " + id + " not found"));
    }

    @Transactional(readOnly = true)
    public Account getByAccountNumber(String accountNumber) {
        return repository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new NotFoundException("Account " + accountNumber + " not found"));
    }

    @Transactional
    public Account create(String ownerName, String currency, BigDecimal openingBalance) {
        String number = generateUniqueAccountNumber();
        Account account = new Account(number, ownerName,
                currency == null ? "CAD" : currency,
                openingBalance == null ? BigDecimal.ZERO : openingBalance);
        return repository.save(account);
    }

    private String generateUniqueAccountNumber() {
        String number;
        do {
            long n = ThreadLocalRandom.current().nextLong(1_000_000_000L, 9_999_999_999L);
            number = "CA" + n;
        } while (repository.existsByAccountNumber(number));
        return number;
    }
}
