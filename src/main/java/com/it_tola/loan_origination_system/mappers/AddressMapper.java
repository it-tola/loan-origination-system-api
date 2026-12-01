    package com.it_tola.loan_origination_system.mappers;

    import com.it_tola.loan_origination_system.common.entity.Address;
    import com.it_tola.loan_origination_system.dto.AddressDto;
    import org.mapstruct.Mapper;

    @Mapper(componentModel = "spring")
    public interface AddressMapper {

        AddressDto todto(Address address);

        Address toEntity(AddressDto addressDto);
    }
