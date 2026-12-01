package com.it_tola.loan_origination_system.repository;

import com.it_tola.loan_origination_system.common.entity.AuthSession;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;
import java.util.UUID;

public interface AuthSessionRepository extends MongoRepository<AuthSession, UUID> {
    Optional<AuthSession> findByRefreshTokenHash(String refreshTokenHash);
}