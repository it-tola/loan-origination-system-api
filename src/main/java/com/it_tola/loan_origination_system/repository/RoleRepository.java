package com.it_tola.loan_origination_system.repository;

import com.it_tola.loan_origination_system.common.entity.Role;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.UUID;
import java.util.Optional;

public interface RoleRepository extends MongoRepository<Role, UUID> {
    boolean existsByNameIgnoreCase(String name);

    Optional<Role> findByNameIgnoreCase(String name);
}