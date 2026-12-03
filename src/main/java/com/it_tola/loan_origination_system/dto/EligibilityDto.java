package com.it_tola.loan_origination_system.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EligibilityDto {
    @Min(0)
    private Integer minAge;

    @Min(0)
    private Integer maxAge;

    @DecimalMin("0.0")
    private BigDecimal minMonthlyIncome;

    @Min(0)
    private Integer minEmploymentMonths;

    private List<String> allowedCustomerTypes;
}