package com.it_tola.loan_origination_system.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.UUID;

@Slf4j
@Service
public class JwtTokenService {
    private final String configuredSecret;
    private final long accessTokenMinutes;
    private SecretKey signingKey;

    public JwtTokenService(
            @Value("${los.auth.jwt-secret:}") String configuredSecret,
            @Value("${los.auth.access-token-minutes:15}") long accessTokenMinutes) {
        this.configuredSecret = configuredSecret;
        this.accessTokenMinutes = accessTokenMinutes;
    }

    @PostConstruct
    void initializeKey() {
        if (configuredSecret == null || configuredSecret.isBlank()) {
            byte[] generated = new byte[32];
            new SecureRandom().nextBytes(generated);
            signingKey = Keys.hmacShaKeyFor(generated);
            log.warn("LOS_AUTH_JWT_SECRET is unset; generated a temporary key. Existing access tokens will stop working after restart.");
            return;
        }
        byte[] decoded;
        try {
            decoded = Decoders.BASE64.decode(configuredSecret);
        } catch (IllegalArgumentException ex) {
            throw new IllegalStateException("LOS_AUTH_JWT_SECRET must be a Base64-encoded key of at least 32 bytes", ex);
        }
        if (decoded.length < 32) {
            throw new IllegalStateException("LOS_AUTH_JWT_SECRET must decode to at least 32 bytes");
        }
        signingKey = Keys.hmacShaKeyFor(decoded);
    }

    public String createAccessToken(UUID userId, UUID sessionId) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(userId.toString())
                .claim("sid", sessionId.toString())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(accessTokenMinutes * 60)))
                .signWith(signingKey)
                .compact();
    }

    public TokenClaims parse(String token) {
        Claims claims = Jwts.parser().verifyWith(signingKey).build().parseSignedClaims(token).getPayload();
        return new TokenClaims(UUID.fromString(claims.getSubject()), UUID.fromString(claims.get("sid", String.class)));
    }

    public Instant accessTokenExpiry() {
        return Instant.now().plusSeconds(accessTokenMinutes * 60);
    }

    public record TokenClaims(UUID userId, UUID sessionId) {
    }
}