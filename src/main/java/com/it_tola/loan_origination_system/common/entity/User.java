package com.it_tola.loan_origination_system.common.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.it_tola.loan_origination_system.common.enums.UserStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.HashSet;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = "passwordHash")
@Document("users")
public class User extends BaseAuditEntity {
    @Id
    private UUID id;

    @NotBlank
    @Indexed(unique = true)
    private String username;

    @NotBlank
    @Email
    @Indexed(unique = true)
    private String email;

    @NotBlank
    @JsonIgnore
    private String passwordHash;

    private String fullName;

    private String phoneNumber;

    @NotNull
    private UserStatus status;

    @lombok.Builder.Default
    private Set<UUID> roleIds = new HashSet<>();

    private int failedLoginAttempts;

    private Instant lockedUntil;

    @JsonIgnore
    private String otpHash;

    @JsonIgnore
    private Instant otpExpiresAt;

    @JsonIgnore
    private Instant otpSentAt;

    @JsonIgnore
    private int otpFailedAttempts;
}