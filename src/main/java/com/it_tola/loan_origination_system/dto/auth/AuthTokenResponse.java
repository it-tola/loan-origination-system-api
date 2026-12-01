package com.it_tola.loan_origination_system.dto.auth;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record AuthTokenResponse(
        String tokenType,
        String accessToken,
        String refreshToken,
        Instant accessTokenExpiresAt,
        UUID userId,
        String username,
        Set<String> roles,
        Set<String> permissions
) {
}