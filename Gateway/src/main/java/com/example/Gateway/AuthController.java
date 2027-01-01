package com.example.Gateway;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;

/** Issues tokens for the two configured accounts: "admin" (read and write) and "user" (read only). */
@RestController
@RequestMapping("/auth")
public class AuthController {

    private static final Duration LIFETIME = Duration.ofHours(1);

    private record Account(String password, List<String> roles) {
    }

    public record LoginRequest(@NotBlank String username, @NotBlank String password) {
    }

    public record TokenResponse(String token, String tokenType, long expiresIn) {
    }

    private final JwtEncoder encoder;
    private final Map<String, Account> accounts;

    public AuthController(JwtEncoder encoder,
                          @Value("${security.users.admin-password}") String adminPassword,
                          @Value("${security.users.user-password}") String userPassword) {
        this.encoder = encoder;
        this.accounts = Map.of(
                "admin", new Account(adminPassword, List.of("ADMIN", "USER")),
                "user", new Account(userPassword, List.of("USER")));
    }

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        Account account = accounts.get(request.username());
        if (account == null || account.password().isBlank()
                || !MessageDigest.isEqual(account.password().getBytes(StandardCharsets.UTF_8),
                request.password().getBytes(StandardCharsets.UTF_8))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Wrong username or password");
        }
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(request.username())
                .issuedAt(now)
                .expiresAt(now.plus(LIFETIME))
                .claim("roles", account.roles())
                .build();
        String token = encoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
        return new TokenResponse(token, "Bearer", LIFETIME.toSeconds());
    }
}
