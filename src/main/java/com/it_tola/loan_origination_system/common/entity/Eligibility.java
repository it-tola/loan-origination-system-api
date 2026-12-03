package com.it_tola.loan_origination_system.common.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Eligibility {
    private Integer minAge;
    private Integer maxAge;

    @Field(targetType = FieldType.DECIMAL128)
    private BigDecimal minMonthlyIncome;
    private Integer minEmploymentMonths;
    private List<String> allowedCustomerTypes;
}