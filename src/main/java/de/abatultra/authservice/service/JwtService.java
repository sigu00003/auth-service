package de.abatultra.authservice.service;

import de.abatultra.authservice.config.JwtKeyProvider;
import de.abatultra.authservice.model.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;

/**
 * Service for generating and validating JWT tokens.
 * Uses RSA keys provided by JwtKeyProvider.
 */

@Service
public class JwtService {

    private final JwtKeyProvider keys;
    private final String issuer;
    private final String audience;
    private final long expirationMinutes;

    public JwtService(JwtKeyProvider keys,
                      @Value("${auth.jwt.issuer}") String issuer,
                      @Value("${auth.jwt.audience}") String audience,
                      @Value("${auth.jwt.expiration-minutes:15}") long expirationMinutes) {
        this.keys = keys;
        this.issuer = issuer;
        this.audience = audience;
        this.expirationMinutes = expirationMinutes;
    }

    public String generateToken(User user) {
        Instant now = Instant.now();
        return Jwts.builder()
                .header().keyId(keys.keyId()).and()
                // Payload claims
                .id(UUID.randomUUID().toString())
                .issuer(issuer)
                .audience().add(audience).and()
                .subject(user.getId().toString())
                .claim("username", user.getUsername())
                .claim("role", user.getRole().name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(expirationMinutes, ChronoUnit.MINUTES)))
                // Signature
                .signWith(keys.privateKey(), Jwts.SIG.RS256)
                .compact();
    }

    // Parse and validate a JWT token, returning the claims if valid, or throwing an exception if invalid.
    public Claims parse(String token) {
        return Jwts.parser()
                .verifyWith(keys.publicKey())
                .requireIssuer(issuer)
                .requireAudience(audience)
                .clockSkewSeconds(30)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public long getExpirationSeconds() {
        return expirationMinutes * 60;
    }
}