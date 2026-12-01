package com.it_tola.loan_origination_system.services;

import com.it_tola.loan_origination_system.common.entity.Customer;
import com.it_tola.loan_origination_system.customeResponse.MultipleResponse;
import com.it_tola.loan_origination_system.dto.CustomerDto;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface CustomerService {

    Customer create(Customer customer);

    MultipleResponse<CustomerDto> getCustomers(Pageable pageable);

    Customer findByCif(String cif);

    CustomerDto updateCustomer(UUID id, CustomerDto customerDto);
}
