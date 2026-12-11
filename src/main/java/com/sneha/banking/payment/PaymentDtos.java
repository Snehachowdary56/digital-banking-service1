package com.sneha.banking.payment;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;

public final class PaymentDtos {

    private PaymentDtos() {
    }

    public record TransferRequest(
            @NotBlank String fromAccount,
            @NotBlank String toAccount,
            @NotNull @DecimalMin(value = "0.01", message = "amount must be positive") BigDecimal amount,
            @Size(max = 140) String reference) {
    }

    public record PaymentResponse(
            Long id,
            String fromAccount,
            String toAccount,
            BigDecimal amount,
            String currency,
            String reference,
            String status,
            Instant createdAt) {

        public static PaymentResponse from(Payment p) {
            return new PaymentResponse(
                    p.getId(),
                    p.getFromAccount(),
                    p.getToAccount(),
                    p.getAmount(),
                    p.getCurrency(),
                    p.getReference(),
                    p.getStatus(),
                    p.getCreatedAt());
        }
    }
}
