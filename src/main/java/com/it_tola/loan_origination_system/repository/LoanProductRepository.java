package com.it_tola.loan_origination_system.repository;

import com.it_tola.loan_origination_system.common.entity.LoanProduct;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.UUID;

public interface LoanProductRepository extends MongoRepository<LoanProduct, UUID> {
}
