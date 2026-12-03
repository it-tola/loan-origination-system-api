package com.it_tola.loan_origination_system.dto;

import com.it_tola.loan_origination_system.common.enums.FeeCalcType;
import com.it_tola.loan_origination_system.common.enums.FeeType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FeeConfigDto {
    @NotNull
    private FeeType type;

    @NotNull
    private FeeCalcType calcType;

    @NotNull
    @DecimalMin("0.0")
    private BigDecimal value;

    private Boolean deductedUpfront;
}