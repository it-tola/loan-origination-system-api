package com.it_tola.loan_origination_system.mappers;

import com.it_tola.loan_origination_system.common.entity.LoanProduct;
import com.it_tola.loan_origination_system.dto.LoanProductDto;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring",unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface LoanProductMapper {
    @BeanMapping(builder = @Builder(disableBuilder = true))
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "version", ignore = true)
    LoanProduct toEntity(LoanProductDto dto);

    LoanProductDto toDto(LoanProduct entity);

    List<LoanProductDto> toDtoList(List<LoanProduct> entities);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "version", ignore = true)
    void updateEntity(LoanProductDto dto, @MappingTarget LoanProduct entity);
}
