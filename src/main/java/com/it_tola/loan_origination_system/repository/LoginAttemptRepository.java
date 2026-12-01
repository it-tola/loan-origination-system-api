package com.it_tola.loan_origination_system.repository;

import com.it_tola.loan_origination_system.common.entity.LoginAttempt;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.UUID;
import java.time.Instant;

public interface LoginAttemptRepository extends MongoRepository<LoginAttempt, UUID> {
	long countByIpAddressAndSuccessfulFalseAndAttemptedAtAfter(String ipAddress, Instant after);
}