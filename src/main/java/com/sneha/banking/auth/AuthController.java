package com.sneha.banking.auth;

import com.sneha.banking.common.BadRequestException;
import com.sneha.banking.security.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.PostConstruct;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Demo authentication endpoint. In a real deployment this would validate against
 * an identity provider or user service; here two seeded users are used so the
 * JWT-secured APIs can be exercised end to end.
 */
@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication", description = "Obtain a JWT access token")
public class AuthController {

    public record LoginRequest(@NotBlank String username, @NotBlank String password) {
    }

    public record AuthResponse(String token, String tokenType, List<String> roles) {
    }

    private record UserRecord(String passwordHash, List<String> roles) {
    }

    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final Map<String, UserRecord> users = new ConcurrentHashMap<>();

    public AuthController(JwtService jwtService, PasswordEncoder passwordEncoder) {
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
    }

    @PostConstruct
    void seedUsers() {
        users.put("demo", new UserRecord(passwordEncoder.encode("demo123"), List.of("USER")));
        users.put("admin", new UserRecord(passwordEncoder.encode("admin123"), List.of("USER", "ADMIN")));
    }

    @PostMapping("/login")
    @Operation(summary = "Exchange username/password for a JWT")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        UserRecord user = users.get(request.username());
        if (user == null || !passwordEncoder.matches(request.password(), user.passwordHash())) {
            throw new BadRequestException("Invalid username or password");
        }
        String token = jwtService.generateToken(request.username(), user.roles());
        return new AuthResponse(token, "Bearer", user.roles());
    }
}
