package com.it_tola.loan_origination_system.services.serviceImpl;

import com.it_tola.loan_origination_system.Exception.ResourceNotFoundhandler;
import com.it_tola.loan_origination_system.common.entity.Customer;
import com.it_tola.loan_origination_system.common.enums.KycStatus;
import com.it_tola.loan_origination_system.customeResponse.MultipleResponse;
import com.it_tola.loan_origination_system.dto.CustomerDto;
import com.it_tola.loan_origination_system.mappers.CustomerMapper;
import com.it_tola.loan_origination_system.repository.CustomerRepository;
import com.it_tola.loan_origination_system.services.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;

    @Override
    public Customer create(Customer customer) {

        if (customerRepository.existsByCif(customer.getCif())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "CIF already exists");
        }

        customer.setKycStatus(KycStatus.PENDING);

        return customerRepository.save(customer);
    }

    @Override
    public MultipleResponse<CustomerDto> getCustomers(Pageable pageable) {
        Page<CustomerDto> dtoPage = customerRepository.findAll(pageable)
                .map(customerMapper::toCustomerResponse);
        return MultipleResponse.success("Customers retrived successfully",dtoPage);
    }

    @Override
    public Customer findByCif(String cif) {

        return customerRepository.findByCif(cif)
                .orElseThrow(() -> new ResourceNotFoundhandler("system can not find customer by cif" + cif));
    }

    @Override
    public CustomerDto updateCustomer(UUID id, CustomerDto customerDto) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundhandler("Customer not found: " + id));

        if (customerDto.getCif() != null
                && !customerDto.getCif().equals(customer.getCif())
                && customerRepository.existsByCif(customerDto.getCif())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "CIF already exists");
        }

        customerMapper.updateEntity(customerDto, customer);
        customer.setUpdatedAt(Instant.now());
        return customerMapper.toCustomerResponse(customerRepository.save(customer));
    }

}
