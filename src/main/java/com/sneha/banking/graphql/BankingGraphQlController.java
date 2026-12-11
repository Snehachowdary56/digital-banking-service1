package com.sneha.banking.graphql;

import com.sneha.banking.account.Account;
import com.sneha.banking.account.AccountService;
import com.sneha.banking.payment.Payment;
import com.sneha.banking.payment.PaymentService;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

/**
 * GraphQL read API over accounts and payments. Field names match schema.graphqls.
 */
@Controller
public class BankingGraphQlController {

    private final AccountService accountService;
    private final PaymentService paymentService;

    public BankingGraphQlController(AccountService accountService, PaymentService paymentService) {
        this.accountService = accountService;
        this.paymentService = paymentService;
    }

    public record AccountGql(String id, String accountNumber, String ownerName,
                             String currency, double balance, String createdAt) {
        static AccountGql from(Account a) {
            return new AccountGql(String.valueOf(a.getId()), a.getAccountNumber(), a.getOwnerName(),
                    a.getCurrency(), a.getBalance().doubleValue(), a.getCreatedAt().toString());
        }
    }

    public record PaymentGql(String id, String fromAccount, String toAccount, double amount,
                             String currency, String reference, String status, String createdAt) {
        static PaymentGql from(Payment p) {
            return new PaymentGql(String.valueOf(p.getId()), p.getFromAccount(), p.getToAccount(),
                    p.getAmount().doubleValue(), p.getCurrency(), p.getReference(),
                    p.getStatus(), p.getCreatedAt().toString());
        }
    }

    @QueryMapping
    public List<AccountGql> accounts() {
        return accountService.findAll().stream().map(AccountGql::from).toList();
    }

    @QueryMapping
    public AccountGql account(@Argument String accountNumber) {
        return AccountGql.from(accountService.getByAccountNumber(accountNumber));
    }

    @QueryMapping
    public List<PaymentGql> payments() {
        return paymentService.findAll().stream().map(PaymentGql::from).toList();
    }
}
