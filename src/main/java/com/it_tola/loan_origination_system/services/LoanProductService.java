package com.it_tola.loan_origination_system.services;

import com.it_tola.loan_origination_system.common.enums.ProductStatus;
import com.it_tola.loan_origination_system.dto.LoanProductDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface LoanProductService {
    LoanProductDto create(LoanProductDto loanProductDto);
    LoanProductDto update(UUID id, LoanProductDto loanProductDto);
    LoanProductDto getById(UUID id);
    LoanProductDto getByCode(String code);
    Page<LoanProductDto> search(ProductStatus productStatus, String keyWord, Pageable pageable);
    LoanProductDto changeStatus(UUID id, ProductStatus productStatus);
    void delete(UUID id);
}
