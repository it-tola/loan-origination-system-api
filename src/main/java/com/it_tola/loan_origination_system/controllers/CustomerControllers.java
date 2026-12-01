package com.it_tola.loan_origination_system.controllers;

import com.it_tola.loan_origination_system.common.entity.Customer;
import com.it_tola.loan_origination_system.customeResponse.MultipleResponse;
import com.it_tola.loan_origination_system.customeResponse.SimpleResponse;
import com.it_tola.loan_origination_system.dto.CustomerDto;
import com.it_tola.loan_origination_system.mappers.CustomerMapper;
import com.it_tola.loan_origination_system.services.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/customer")
@RequiredArgsConstructor
public class CustomerControllers {

    private final CustomerService customerService;
    private final CustomerMapper customerMapper;

    @PostMapping
    @PreAuthorize("hasAuthority('CUSTOMER:WRITE')")
    public ResponseEntity<SimpleResponse<CustomerDto>> create(@RequestBody @Valid CustomerDto customerDto) {
        Customer customer = customerMapper.toEntity(customerDto);
        customer = customerService.create(customer);

        CustomerDto response = customerMapper.toCustomerResponse(customer);

        SimpleResponse<CustomerDto> body = SimpleResponse.success(
                HttpStatus.CREATED, "create customer successfully", true, response);

        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    @GetMapping("/{cif}")
    @PreAuthorize("hasAuthority('CUSTOMER:READ')")
    public ResponseEntity<SimpleResponse<CustomerDto>> findByCif(@PathVariable String cif){
        Customer customer = customerService.findByCif(cif);
        CustomerDto entity = customerMapper.toCustomerResponse(customer);
        return ResponseEntity.ok(SimpleResponse.success("system find customer by cif successfully",entity));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('CUSTOMER:READ')")
    public ResponseEntity<MultipleResponse<CustomerDto>> getCustomers(@PageableDefault(size = 20,sort = "createdAt",direction = Sort.Direction.DESC) Pageable pageable){
        return ResponseEntity.ok(customerService.getCustomers(pageable));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('CUSTOMER:WRITE')")
    public ResponseEntity<SimpleResponse<CustomerDto>> updateInfo(@PathVariable UUID id, @RequestBody @Valid CustomerDto customerDto){
        CustomerDto updatedCustomer = customerService.updateCustomer(id, customerDto);
        return ResponseEntity.ok(SimpleResponse
                .success("Customer information updated successfully", updatedCustomer));
    }

}
