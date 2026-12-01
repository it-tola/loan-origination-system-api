package com.it_tola.loan_origination_system.repository;

import com.it_tola.loan_origination_system.common.entity.Permission;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.UUID;
import java.util.Optional;

public interface PermissionRepository extends MongoRepository<Permission, UUID> {
    boolean existsByCodeIgnoreCase(String code);

    Optional<Permission> findByCodeIgnoreCase(String code);
}