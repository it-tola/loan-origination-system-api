package com.it_tola.loan_origination_system.repository;

import com.it_tola.loan_origination_system.common.entity.Customer;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;
import java.util.UUID;

public interface CustomerRepository extends MongoRepository<Customer, UUID> {
    Optional<Customer> findByCif(String cif);  
    boolean existsByCif(String cif);
}