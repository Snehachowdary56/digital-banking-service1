package com.sneha.banking.account;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.time.Instant;

/**
 * Request/response DTOs for the account API, kept separate from the JPA entity.
 */
public final class AccountDtos {

    private AccountDtos() {
    }

    public record CreateAccountRequest(
            @NotBlank String ownerName,
            @Pattern(regexp = "^[A-Z]{3}$", message = "currency must be a 3-letter ISO code") String currency,
            @PositiveOrZero BigDecimal openingBalance) {
    }

    public record AccountResponse(
            Long id,
            String accountNumber,
            String ownerName,
            String currency,
            BigDecimal balance,
            Instant createdAt) {

        public static AccountResponse from(Account a) {
            return new AccountResponse(
                    a.getId(),
                    a.getAccountNumber(),
                    a.getOwnerName(),
                    a.getCurrency(),
                    a.getBalance(),
                    a.getCreatedAt());
        }
    }
}
