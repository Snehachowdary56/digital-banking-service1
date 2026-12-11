package com.sneha.banking;

import com.sneha.banking.account.Account;
import com.sneha.banking.account.AccountRepository;
import com.sneha.banking.common.BadRequestException;
import com.sneha.banking.payment.Payment;
import com.sneha.banking.payment.PaymentRepository;
import com.sneha.banking.payment.PaymentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Unit tests for the money-transfer logic, with repositories mocked (JUnit 5 + Mockito).
 */
@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private PaymentService paymentService;

    @Test
    void transfer_movesFundsBetweenAccounts() {
        Account from = new Account("CA1000000001", "Ada", "CAD", new BigDecimal("1000.00"));
        Account to = new Account("CA1000000002", "Alan", "CAD", new BigDecimal("100.00"));
        when(accountRepository.findByAccountNumber("CA1000000001")).thenReturn(Optional.of(from));
        when(accountRepository.findByAccountNumber("CA1000000002")).thenReturn(Optional.of(to));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(inv -> inv.getArgument(0));

        Payment payment = paymentService.transfer("CA1000000001", "CA1000000002",
                new BigDecimal("250.00"), "rent");

        assertThat(from.getBalance()).isEqualByComparingTo("750.00");
        assertThat(to.getBalance()).isEqualByComparingTo("350.00");
        assertThat(payment.getStatus()).isEqualTo("COMPLETED");
        assertThat(payment.getAmount()).isEqualByComparingTo("250.00");
    }

    @Test
    void transfer_rejectsInsufficientFunds() {
        Account from = new Account("CA1000000001", "Ada", "CAD", new BigDecimal("100.00"));
        Account to = new Account("CA1000000002", "Alan", "CAD", new BigDecimal("0.00"));
        when(accountRepository.findByAccountNumber("CA1000000001")).thenReturn(Optional.of(from));
        when(accountRepository.findByAccountNumber("CA1000000002")).thenReturn(Optional.of(to));

        assertThatThrownBy(() -> paymentService.transfer("CA1000000001", "CA1000000002",
                new BigDecimal("500.00"), "too much"))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Insufficient funds");
    }
}
