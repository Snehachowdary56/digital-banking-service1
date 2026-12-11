package com.sneha.banking.payment;

import com.sneha.banking.account.Account;
import com.sneha.banking.account.AccountRepository;
import com.sneha.banking.common.BadRequestException;
import com.sneha.banking.common.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final AccountRepository accountRepository;

    public PaymentService(PaymentRepository paymentRepository, AccountRepository accountRepository) {
        this.paymentRepository = paymentRepository;
        this.accountRepository = accountRepository;
    }

    @Transactional(readOnly = true)
    public List<Payment> findAll() {
        return paymentRepository.findAll();
    }

    /**
     * Transfers money between two accounts atomically. Validates existence,
     * currency match and sufficient funds before debiting and crediting.
     */
    @Transactional
    public Payment transfer(String fromAccount, String toAccount, BigDecimal amount, String reference) {
        if (fromAccount.equals(toAccount)) {
            throw new BadRequestException("Source and destination accounts must differ");
        }

        Account from = accountRepository.findByAccountNumber(fromAccount)
                .orElseThrow(() -> new NotFoundException("Account " + fromAccount + " not found"));
        Account to = accountRepository.findByAccountNumber(toAccount)
                .orElseThrow(() -> new NotFoundException("Account " + toAccount + " not found"));

        if (!from.getCurrency().equals(to.getCurrency())) {
            throw new BadRequestException("Currency mismatch between accounts");
        }
        if (from.getBalance().compareTo(amount) < 0) {
            throw new BadRequestException("Insufficient funds in account " + fromAccount);
        }

        from.setBalance(from.getBalance().subtract(amount));
        to.setBalance(to.getBalance().add(amount));
        accountRepository.save(from);
        accountRepository.save(to);

        Payment payment = new Payment(fromAccount, toAccount, amount,
                from.getCurrency(), reference, "COMPLETED");
        return paymentRepository.save(payment);
    }
}
