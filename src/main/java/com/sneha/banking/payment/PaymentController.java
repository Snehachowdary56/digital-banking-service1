package com.sneha.banking.payment;

import com.sneha.banking.payment.PaymentDtos.PaymentResponse;
import com.sneha.banking.payment.PaymentDtos.TransferRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/payments")
@Tag(name = "Payments", description = "Transfer money between accounts")
public class PaymentController {

    private final PaymentService service;

    public PaymentController(PaymentService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "List all payments")
    public List<PaymentResponse> list() {
        return service.findAll().stream().map(PaymentResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Make a transfer between two accounts")
    public PaymentResponse transfer(@Valid @RequestBody TransferRequest request) {
        Payment payment = service.transfer(
                request.fromAccount(), request.toAccount(), request.amount(), request.reference());
        return PaymentResponse.from(payment);
    }
}
