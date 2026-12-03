package com.it_tola.loan_origination_system.repository;

import com.it_tola.loan_origination_system.common.entity.LoanProduct;
import com.it_tola.loan_origination_system.common.enums.ProductStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;
import java.util.UUID;

public interface LoanProductRepository extends MongoRepository<LoanProduct, UUID> {
    Optional<LoanProduct> findByCode(String code);
    Boolean existsByCode(String code);
    Page<LoanProduct> findByStatus(ProductStatus productStatus, Pageable pageable);
    Page<LoanProduct> findByNameContainingIgnoreCase(String name , Pageable pageable);
    Page<LoanProduct> findByStatusAndNameContainingIgnoreCase(ProductStatus productStatus,String nname ,Pageable pageable);

}
