package com.it_tola.loan_origination_system.common.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document("login_attempts")
public class LoginAttempt {
    @Id
    private UUID id;

    @Indexed
    private String username;

    @Indexed
    private UUID userId;

    @Indexed
    private String ipAddress;

    private String deviceName;

    private String userAgent;

    private String location;

    private boolean successful;

    @Indexed(expireAfter = "90d")
    private Instant attemptedAt;
}