package com.it_tola.loan_origination_system.common.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.UUID;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Document("auth_sessions")
public class AuthSession extends BaseAuditEntity {
    @Id
    private UUID id;

    @Indexed
    private UUID userId;

    @Indexed(unique = true)
    private String refreshTokenHash;

    @Indexed(expireAfter = "0s")
    private Instant expiresAt;

    private Instant revokedAt;

    private Instant lastUsedAt;

    private String ipAddress;

    private String deviceName;

    private String userAgent;

    private String location;
}