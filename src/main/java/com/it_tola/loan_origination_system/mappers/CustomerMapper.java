package com.it_tola.loan_origination_system.mappers;

import com.it_tola.loan_origination_system.common.entity.Customer;
import com.it_tola.loan_origination_system.dto.CustomerDto;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring",uses = AddressMapper.class)
public interface CustomerMapper {

    @Mapping(source = "address", target = "addressDto")
    @Mapping(source = "kycStatus", target = "kycEnums")
    CustomerDto  toCustomerResponse (Customer customer);

    @Mapping(source = "addressDto", target = "address")
    @Mapping(source = "kycEnums", target = "kycStatus")
    Customer toEntity(CustomerDto customerDto);


    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(source = "addressDto", target = "address")
    @Mapping(source = "kycEnums", target = "kycStatus")
    void updateEntity(CustomerDto dto, @MappingTarget Customer customer);
}
