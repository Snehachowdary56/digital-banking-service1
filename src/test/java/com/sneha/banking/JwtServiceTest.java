package com.sneha.banking;

import com.sneha.banking.security.JwtService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for JWT generation and validation.
 */
class JwtServiceTest {

    private static final String SECRET =
            "c25laGEtZGlnaXRhbC1iYW5raW5nLWRlbW8tc2lnbmluZy1rZXktMDEyMzQ1Njc4OQ==";

    private final JwtService jwtService = new JwtService(SECRET, 60);

    @Test
    void generatedToken_roundTripsUsernameAndRoles() {
        String token = jwtService.generateToken("demo", List.of("USER"));

        assertThat(jwtService.isValid(token)).isTrue();
        assertThat(jwtService.extractUsername(token)).isEqualTo("demo");
        assertThat(jwtService.extractRoles(token)).containsExactly("USER");
    }

    @Test
    void tamperedToken_isNotValid() {
        String token = jwtService.generateToken("demo", List.of("USER"));
        String tampered = token.substring(0, token.length() - 2) + "xx";

        assertThat(jwtService.isValid(tampered)).isFalse();
    }
}
