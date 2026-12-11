package com.sneha.banking.account;

import com.sneha.banking.account.AccountDtos.AccountResponse;
import com.sneha.banking.account.AccountDtos.CreateAccountRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/accounts")
@Tag(name = "Accounts", description = "Create and query bank accounts")
public class AccountController {

    private final AccountService service;

    public AccountController(AccountService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "List all accounts")
    public List<AccountResponse> list() {
        return service.findAll().stream().map(AccountResponse::from).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get an account by id")
    public AccountResponse getById(@PathVariable Long id) {
        return AccountResponse.from(service.getById(id));
    }

    @PostMapping
    @Operation(summary = "Open a new account")
    public ResponseEntity<AccountResponse> create(@Valid @RequestBody CreateAccountRequest request,
                                                  UriComponentsBuilder uriBuilder) {
        Account created = service.create(request.ownerName(), request.currency(), request.openingBalance());
        URI location = uriBuilder.path("/api/v1/accounts/{id}").buildAndExpand(created.getId()).toUri();
        return ResponseEntity.created(location).body(AccountResponse.from(created));
    }
}
